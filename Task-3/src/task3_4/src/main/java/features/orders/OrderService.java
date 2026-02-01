package features.orders;

import common.status.BookStatus;
import common.status.OrderStatus;
import cvs.applier.OrderCsvDtoApplier;
import cvs.exporter.OrderCsvExporter;
import cvs.importer.OrderCsvImporter;
import dao.jpa.JpaTransactionManager;
import di.annotation.Component;
import di.annotation.Inject;
import di.annotation.Singleton;
import exceptions.domain.DomainException;
import exceptions.domain.InvalidOrderStateException;
import exceptions.domain.OrderNotFoundException;
import features.books.Book;
import features.books.BookService;
import features.customers.Customer;
import features.customers.CustomerService;
import features.requests.RequestService;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@Singleton
public class OrderService {
    @Inject
    private JpaTransactionManager tm;

    @Inject
    private OrderRepository repo;

    @Inject
    private RequestService requestService;

    @Inject
    private CustomerService customerService;

    @Inject
    private BookService bookService;

    public OrderService() {
    }

    public OrderRepository getOrderRepository() {
        return repo;
    }

    public CustomerService getCustomerService() {
        return customerService;
    }

    public BookService getBookService() {
        return bookService;
    }

    public List<Order> getAllOrders() {
        return repo.findAllOrders();
    }

    public Order getOrderById(long id) {
        Order order = repo.findOrderById(id);
        if (order == null) throw new OrderNotFoundException(id);
        return order;
    }

    public Order createOrder(List<Book> books, Customer customer) {
        return tm.inTransaction(em -> createOrder(em, books, customer));
    }

    private Order createOrder(EntityManager em, List<Book> books, Customer customer) {
        if (em == null) throw new DomainException("Невозможно создать заказ: entityManager=null");

        if (customer == null) {
            throw new DomainException("Невозможно создать заказ: покупатель не указан.");
        }
        if (books == null || books.isEmpty()) {
            throw new DomainException("Невозможно создать заказ: список книг пуст.");
        }
        if (books.stream().anyMatch(b -> b == null)) {
            throw new DomainException("Невозможно создать заказ: обнаружена некорректная книга в списке.");
        }

        Order order = new Order();
        order.setOrderedBooks(new ArrayList<>(books));
        order.setCustomer(customer);
        order.setStatus(OrderStatus.NEW);

        double totalPrice = books.stream()
                .mapToDouble(Book::getPrice)
                .sum();
        order.setTotalPrice(totalPrice);

        repo.addOrder(em, order);

            for (Book book : books) {
                if (book.getStatus() == BookStatus.MISSING) {
                    requestService.createOrAppendRequest(em, book, order);
                }
            }

        return order;
    }

    public void updateOrder(Order incoming) {
        tm.inTransactionVoid(em -> updateOrder(em, incoming));
    }

    private void updateOrder(EntityManager em, Order incoming) {
        if (em == null) throw new DomainException("Невозможно обновить заказ: entityManager=null");
        if (incoming == null) throw new DomainException("Невозможно обновить заказ: данные не указаны.");

        Order existing = repo.findOrderById(em, incoming.getId());
        if (existing == null) throw new OrderNotFoundException(incoming.getId());

        existing.setOrderedBooks(new ArrayList<>(incoming.getOrderedBooks()));
        existing.setCustomer(incoming.getCustomer());
        existing.setStatus(incoming.getStatus());
        existing.setCompletionDate(incoming.getCompletionDate());
        existing.setTotalPrice(incoming.getTotalPrice());

        repo.updateOrder(em, existing);
    }

    public void attachCustomer(long orderId, Customer customer) {
        tm.inTransactionVoid(em -> attachCustomer(em, orderId, customer));
    }

    private void attachCustomer(EntityManager em, long orderId, Customer customer) {
        if (em == null) throw new DomainException("Невозможно привязать клиента: entityManager=null");

        Order order = repo.findOrderById(em, orderId);
        if (order == null) throw new OrderNotFoundException(orderId);
        if (customer == null) throw new DomainException("Невозможно привязать к заказу пустого клиента.");

        order.setCustomer(customer);
        repo.updateOrder(em, order);
    }

    public void deleteOrder(long id) {
        tm.inTransactionVoid(em -> {
            boolean removed = repo.deleteOrderById(em, id);
            if (!removed) throw new OrderNotFoundException(id);
        });
    }

    public void completeOrder(long id) {
        tm.inTransactionVoid(em -> completeOrder(em, id));
    }

    private void completeOrder(EntityManager em, long id) {
        if (em == null) throw new DomainException("Невозможно завершить заказ: entityManager=null");

        Order order = repo.findOrderById(em, id);
        if (order == null) throw new OrderNotFoundException(id);

        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new InvalidOrderStateException(id, "заказ уже завершён.");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException(id, "невозможно завершить отменённый заказ.");
        }

        List<Book> books = order.getOrderedBooks();
        if (books == null || books.isEmpty()) {
            throw new InvalidOrderStateException(id, "невозможно завершить заказ без книг.");
        }

        boolean hasMissing = books.stream()
                .anyMatch(b -> b.getStatus() == BookStatus.MISSING);

        if (hasMissing) {
            throw new InvalidOrderStateException(
                    id,
                    "невозможно завершить заказ: в заказе есть отсутствующие книги."
            );
        }

        order.setStatus(OrderStatus.COMPLETED);
        order.setCompletionDate(LocalDate.now());

        repo.updateOrder(em, order);
    }

    public void cancelOrder(long id) {
        tm.inTransactionVoid(em -> cancelOrder(em, id));
    }

    private void cancelOrder(EntityManager em, long id) {
        if (em == null) throw new DomainException("Невозможно отменить заказ: entityManager=null");

        Order order = repo.findOrderById(em, id);
        if (order == null) throw new OrderNotFoundException(id);

        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new InvalidOrderStateException(id, "невозможно отменить завершённый заказ.");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException(id, "заказ уже отменён.");
        }

        order.setStatus(OrderStatus.CANCELLED);
        repo.updateOrder(em, order);
    }

    public void importOrdersFromCsv(String filePath,
                                    OrderCsvImporter importer,
                                    OrderCsvDtoApplier applier) {
        List<OrderCsvDto> dtos = importer.importFrom(filePath);
        for (OrderCsvDto dto : dtos) {
            applier.apply(dto);
        }
    }

    public void exportOrdersToCsv(String filePath,
                                  OrderCsvExporter exporter) {
        exporter.exportTo(filePath, repo.findAllOrders());
    }
}
