package features.requests;

import common.status.BookStatus;
import config.BookstoreConfig;
import cvs.applier.RequestCsvDtoApplier;
import cvs.exporter.RequestCsvExporter;
import cvs.importer.RequestCsvImporter;
import exceptions.domain.DomainException;
import exceptions.domain.RequestNotFoundException;
import features.books.Book;
import features.books.BookRepository;
import features.orders.Order;
import features.orders.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RequestService {

    private final RequestRepository requestRepo;
    private final BookRepository bookRepo;
    private final OrderRepository orderRepo;
    private final BookstoreConfig config;

    public RequestService(RequestRepository requestRepo,
                          BookRepository bookRepo,
                          OrderRepository orderRepo,
                          BookstoreConfig config) {
        this.requestRepo = requestRepo;
        this.bookRepo = bookRepo;
        this.orderRepo = orderRepo;
        this.config = config;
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

    @Transactional(readOnly = true)
    public List<Request> getAllRequests() {
        return requestRepo.findAllRequests();
    }

    @Transactional(readOnly = true)
    public List<Request> getAllRequestsWithDetails() {
        List<Request> requests = requestRepo.findAllRequests();
        requests.forEach(request -> {
            request.getWaitingOrders().size();
            for (Order order : request.getWaitingOrders()) {
                order.getOrderedBooks().size();
                if (order.getCustomer() != null) {
                    order.getCustomer().getName();
                }
            }
        });
        return requests;
    }

    @Transactional(readOnly = true)
    public Request getRequestById(long id) {
        Request request = requestRepo.findRequestById(id);
        if (request == null) {
            throw new RequestNotFoundException(id);
        }
        return request;
    }

    @Transactional(readOnly = true)
    public Request findRequestByBook(Book book) {
        if (book == null) {
            throw new DomainException("Невозможно найти запрос: книга не указана.");
        }
        return requestRepo.findRequestByBook(book);
    }

    @Transactional
    public Request createOrAppendRequest(Book missingBook, Order waitingOrder) {
        if (missingBook == null) {
            throw new DomainException("Невозможно создать запрос: книга не указана.");
        }
        if (waitingOrder == null) {
            throw new DomainException("Невозможно создать запрос: заказ не указан.");
        }
        if (missingBook.getId() == 0) {
            throw new DomainException("Невозможно создать запрос: книга без id.");
        }
        if (waitingOrder.getId() == 0) {
            throw new DomainException("Невозможно создать запрос: заказ без id.");
        }

        Request existing = requestRepo.findRequestByBook(missingBook);
        if (existing != null) {
            existing.addWaitingOrder(waitingOrder);
            requestRepo.updateRequest(existing);
            return existing;
        }

        Request request = new Request(missingBook);
        request.addWaitingOrder(waitingOrder);

        requestRepo.addRequest(request);
        return request;
    }

    @Transactional
    public void updateRequest(Request incoming) {
        if (incoming == null) {
            throw new DomainException("Невозможно обновить запрос: данные не указаны.");
        }
        if (incoming.getId() == 0) {
            throw new DomainException("Невозможно обновить запрос: id=0");
        }

        Request existing = requestRepo.findRequestById(incoming.getId());
        if (existing == null) throw new RequestNotFoundException(incoming.getId());

        existing.setBook(incoming.getBook());
        existing.setResolved(incoming.isResolved());

        existing.getWaitingOrders().clear();
        if (incoming.getWaitingOrders() != null) {
            existing.getWaitingOrders().addAll(incoming.getWaitingOrders());
        }

        requestRepo.updateRequest(existing);
    }

    @Transactional
    public void completeRequest(long id) {
        Request r = requestRepo.findRequestById(id);
        if (r == null) throw new RequestNotFoundException(id);
        if (r.isResolved()) {
            throw new DomainException("Запрос ID=" + id + " уже помечен как выполненный.");
        }

        r.setResolved(true);
        requestRepo.updateRequest(r);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fulfillRequest(Book arrivedBook) {
        if (arrivedBook == null) {
            throw new DomainException("Невозможно выполнить запрос: книга не указана.");
        }
        if (arrivedBook.getId() == 0) {
            throw new DomainException("Невозможно выполнить запрос: книга без id.");
        }

        if (!config.isAutoResolveRequestsEnabled()) {
            throw new DomainException(
                    "Автоматическое выполнение запросов при поступлении книги отключено настройками приложения."
            );
        }

        Request request = requestRepo.findRequestByBook(arrivedBook);
        if (request == null) {
            throw new DomainException("Для книги ID=" + arrivedBook.getId() + " нет активного запроса.");
        }
        if (request.isResolved()) {
            throw new DomainException("Запрос ID=" + request.getId() + " уже выполнен.");
        }

        request.resolve();
        requestRepo.updateRequest(request);

        arrivedBook.setStatus(BookStatus.AVAILABLE);
        bookRepo.updateBook(arrivedBook);
    }

    @Transactional
    public void setResolved(long id, boolean resolved) {
        Request request = getRequestById(id);
        request.setResolved(resolved);
        requestRepo.updateRequest(request);
    }

    @Transactional
    public void deleteRequest(long id) {
        boolean removed = requestRepo.deleteRequestById(id);
        if (!removed) throw new RequestNotFoundException(id);
    }

    public void importRequestsFromCsv(String filePath,
                                      RequestCsvImporter importer,
                                      RequestCsvDtoApplier applier) {
        importer.importFrom(filePath).forEach(applier::apply);
    }

    public void exportRequestsToCsv(String filePath,
                                    RequestCsvExporter exporter) {
        exporter.exportTo(filePath, requestRepo.findAllRequests());
    }
}
