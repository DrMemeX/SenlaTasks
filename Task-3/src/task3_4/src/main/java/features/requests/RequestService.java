package features.requests;

import common.status.BookStatus;
import config.BookstoreConfig;
import cvs.applier.RequestCsvDtoApplier;
import cvs.exporter.RequestCsvExporter;
import cvs.importer.RequestCsvImporter;
import dao.jpa.JpaTransactionManager;
import di.annotation.Component;
import di.annotation.Inject;
import di.annotation.Singleton;
import exceptions.domain.DomainException;
import exceptions.domain.RequestNotFoundException;
import features.books.Book;
import features.books.BookRepository;
import features.orders.Order;
import features.orders.OrderRepository;
import jakarta.persistence.EntityManager;

import java.util.List;

@Component
@Singleton
public class RequestService {

    @Inject
    private JpaTransactionManager tm;

    @Inject
    private RequestRepository requestRepo;

    @Inject
    private BookRepository bookRepo;

    @Inject
    private OrderRepository orderRepo;

    @Inject
    private BookstoreConfig config;

    public RequestService() {
    }

    public RequestRepository getRequestRepository() {
        return requestRepo;
    }

    public BookRepository getBookRepository() {
        return bookRepo;
    }

    public OrderRepository getOrderRepository() {
        return orderRepo;
    }

    public List<Request> getAllRequests() {
        return requestRepo.findAllRequests();
    }

    public Request getRequestById(long id) {
        Request request = requestRepo.findRequestById(id);
        if (request == null) {
            throw new RequestNotFoundException(id);
        }
        return request;
    }

    public Request findRequestByBook(Book book) {
        if (book == null) {
            throw new DomainException("Невозможно найти запрос: книга не указана.");
        }
        return requestRepo.findRequestByBook(book);
    }

    public Request createOrAppendRequest(Book missingBook, Order waitingOrder) {
        if (missingBook == null) {
            throw new DomainException("Невозможно создать запрос: книга не указана.");
        }
        if (waitingOrder == null) {
            throw new DomainException("Невозможно создать запрос: заказ не указан.");
        }

        return tm.inTransaction(em -> createOrAppendRequest(em, missingBook, waitingOrder));
    }

    public Request createOrAppendRequest(EntityManager em, Book missingBook, Order waitingOrder) {
        if (em == null) throw new DomainException("Невозможно создать запрос: entityManager=null");
        if (missingBook == null) throw new DomainException("Невозможно создать запрос: книга не указана.");
        if (waitingOrder == null) throw new DomainException("Невозможно создать запрос: заказ не указан.");
        if (missingBook.getId() == 0) throw new DomainException("Невозможно создать запрос: книга без id.");
        if (waitingOrder.getId() == 0) throw new DomainException("Невозможно создать запрос: заказ без id.");

        Request existing = requestRepo.findRequestByBook(em, missingBook);
        if (existing != null) {
            existing.addWaitingOrder(waitingOrder);
            requestRepo.updateRequest(em, existing);
            return existing;
        }

        Request request = new Request(missingBook);
        request.addWaitingOrder(waitingOrder);

        requestRepo.addRequest(em, request);
        return request;
    }

    public void updateRequest(Request incoming) {
        if (incoming == null) throw new DomainException("Невозможно обновить запрос: данные не указаны.");
        tm.inTransactionVoid(em -> updateRequest(em, incoming));
    }

    public void updateRequest(EntityManager em, Request incoming) {
        if (em == null) throw new DomainException("Невозможно обновить запрос: entityManager=null");
        if (incoming == null) throw new DomainException("Невозможно обновить запрос: данные не указаны.");

        Request existing = requestRepo.findRequestById(em, incoming.getId());
        if (existing == null) throw new RequestNotFoundException(incoming.getId());

        existing.setBook(incoming.getBook());
        existing.setResolved(incoming.isResolved());

        existing.getWaitingOrders().clear();
        if (incoming.getWaitingOrders() != null) {
            existing.getWaitingOrders().addAll(incoming.getWaitingOrders());
        }

        requestRepo.updateRequest(em, existing);
    }

    public void completeRequest(long id) {
        tm.inTransactionVoid(em -> completeRequest(em, id));
    }

    public void completeRequest(EntityManager em, long id) {
        if (em == null) throw new DomainException("Невозможно завершить запрос: entityManager=null");

        Request r = requestRepo.findRequestById(em, id);
        if (r == null) throw new RequestNotFoundException(id);
        if (r.isResolved()) {
            throw new DomainException("Запрос ID=" + id + " уже помечен как выполненный.");
        }

        r.setResolved(true);
        requestRepo.updateRequest(em, r);
    }

    public void fulfillRequest(Book arrivedBook) {
        if (arrivedBook == null) throw new DomainException("Невозможно выполнить запрос: книга не указана.");

        if (!config.isAutoResolveRequestsEnabled()) {
            throw new DomainException(
                    "Автоматическое выполнение запросов при поступлении книги отключено настройками приложения."
            );
        }

        tm.inTransactionVoid(em -> fulfillRequest(em, arrivedBook));
    }

    public void fulfillRequest(EntityManager em, Book arrivedBook) {
        if (em == null) throw new DomainException("Невозможно выполнить запрос: entityManager=null");
        if (arrivedBook == null) throw new DomainException("Невозможно выполнить запрос: книга не указана.");
        if (arrivedBook.getId() == 0) throw new DomainException("Невозможно выполнить запрос: книга без id.");

        Request request = requestRepo.findRequestByBook(em, arrivedBook);
        if (request == null) {
            throw new DomainException("Для книги ID=" + arrivedBook.getId() + " нет активного запроса.");
        }

        if (request.isResolved()) {
            throw new DomainException("Запрос ID=" + request.getId() + " уже выполнен.");
        }

        request.resolve();
        requestRepo.updateRequest(em, request);

        arrivedBook.setStatus(BookStatus.AVAILABLE);
        bookRepo.updateBook(em, arrivedBook);
    }

    public void deleteRequest(long id) {
        tm.inTransactionVoid(em -> {
            boolean removed = requestRepo.deleteRequestById(em, id);
            if (!removed) throw new RequestNotFoundException(id);
        });
    }

    public void importRequestsFromCsv(String filePath,
                                      RequestCsvImporter importer,
                                      RequestCsvDtoApplier applier) {
        List<RequestCsvDto> dtos = importer.importFrom(filePath);
        for (RequestCsvDto dto : dtos) {
            applier.apply(dto);
        }
    }

    public void exportRequestsToCsv(String filePath,
                                    RequestCsvExporter exporter) {
        exporter.exportTo(filePath, requestRepo.findAllRequests());
    }
}
