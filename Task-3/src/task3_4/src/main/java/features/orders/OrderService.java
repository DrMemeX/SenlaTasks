package features.orders;

import common.status.BookStatus;
import common.status.OrderStatus;
import cvs.applier.OrderCsvDtoApplier;
import cvs.exporter.OrderCsvExporter;
import cvs.importer.OrderCsvImporter;
import exceptions.domain.DomainException;
import exceptions.domain.InvalidOrderStateException;
import exceptions.domain.OrderNotFoundException;
import features.books.Book;
import features.books.BookService;
import features.customers.Customer;
import features.customers.CustomerService;
import features.requests.RequestService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository repo;
    private final RequestService requestService;
    private final CustomerService customerService;
    private final BookService bookService;

    public OrderService(OrderRepository repo,
                        RequestService requestService,
                        CustomerService customerService,
                        BookService bookService) {
        this.repo = repo;
        this.requestService = requestService;
        this.customerService = customerService;
        this.bookService = bookService;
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

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return repo.findAllOrders();
    }

    @Transactional(readOnly = true)
    public Order getOrderById(long id) {
        Order order = repo.findOrderById(id);
        if (order == null) throw new OrderNotFoundException(id);
        return order;
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByCustomerId(long customerId) {
        return repo.findOrdersByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByUserId(long userId) {
        if (userId <= 0) {
            throw new DomainException("Некорректный id пользователя: " + userId);
        }

        return repo.findOrdersByUserId(userId);
    }

    @Transactional
    public Order createOrder(List<Book> books, Customer customer) {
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

        repo.addOrder(order);

        for (Book book : books) {
            if (book != null && book.getStatus() == BookStatus.MISSING) {
                requestService.createOrAppendRequest(book, order);
            }
        }
        return order;
    }

    @Transactional
    public Order createOrder(features.users.User user, long customerId, List<Long> bookIds) {
        if (user == null || user.getId() == null || user.getId() <= 0) {
            throw new DomainException("Пользователь не аутентифицирован.");
        }

        Customer customer = customerService.getCustomerById(customerId);
        List<Book> books = bookService.getBooksByIds(bookIds);

        Order order = new Order();
        order.setUser(user);
        order.setCustomer(customer);
        order.setOrderedBooks(new ArrayList<>(books));
        order.setStatus(OrderStatus.NEW);

        double totalPrice = books.stream()
                .mapToDouble(Book::getPrice)
                .sum();
        order.setTotalPrice(totalPrice);

        repo.addOrder(order);

        for (Book book : books) {
            if (book != null && book.getStatus() == BookStatus.MISSING) {
                requestService.createOrAppendRequest(book, order);
            }
        }

        return order;
    }

    @Transactional
    public void updateOrder(Order incoming) {
        if (incoming == null) {
            throw new DomainException("Невозможно обновить заказ: данные не указаны.");
        }
        if (incoming.getId() == 0) {
            throw new DomainException("Невозможно обновить заказ: id=0");
        }

        Order existing = repo.findOrderById(incoming.getId());
        if (existing == null) throw new OrderNotFoundException(incoming.getId());

        existing.setOrderedBooks(new ArrayList<>(incoming.getOrderedBooks()));
        existing.setCustomer(incoming.getCustomer());
        existing.setStatus(incoming.getStatus());
        existing.setCompletionDate(incoming.getCompletionDate());
        existing.setTotalPrice(incoming.getTotalPrice());

        repo.updateOrder(existing);
    }

    @Transactional
    public void updateOrder(long id, Long customerId, List<Long> bookIds, OrderStatus status) {
        Order existing = getOrderById(id);
        if (customerId != null) {
            existing.setCustomer(customerService.getCustomerById(customerId));
        }
        if (bookIds != null) {
            List<Book> books = bookService.getBooksByIds(bookIds);
            existing.setOrderedBooks(books);
            double total = books.stream().mapToDouble(Book::getPrice).sum();
            existing.setTotalPrice(total);
        }
        if (status != null) {
            existing.setStatus(status);
            if (status == OrderStatus.COMPLETED) {
                existing.setCompletionDate(LocalDate.now());
            }
        }
        repo.updateOrder(existing);
    }

    @Transactional
    public void attachCustomer(long orderId, Customer customer) {
        Order order = repo.findOrderById(orderId);
        if (order == null) throw new OrderNotFoundException(orderId);
        if (customer == null) throw new DomainException("Невозможно привязать к заказу пустого клиента.");

        order.setCustomer(customer);
        repo.updateOrder(order);
    }

    @Transactional
    public void deleteOrder(long id) {
        boolean removed = repo.deleteOrderById(id);
        if (!removed) throw new OrderNotFoundException(id);
    }

    @Transactional
    public void completeOrder(long id) {
        Order order = repo.findOrderById(id);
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
                .anyMatch(b -> b != null && b.getStatus() == BookStatus.MISSING);

        if (hasMissing) {
            throw new InvalidOrderStateException(
                    id,
                    "невозможно завершить заказ: в заказе есть отсутствующие книги."
            );
        }

        order.setStatus(OrderStatus.COMPLETED);
        order.setCompletionDate(LocalDate.now());

        repo.updateOrder(order);
    }

    @Transactional
    public void cancelOrder(long id) {
        Order order = repo.findOrderById(id);
        if (order == null) throw new OrderNotFoundException(id);

        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new InvalidOrderStateException(id, "невозможно отменить завершённый заказ.");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException(id, "заказ уже отменён.");
        }

        order.setStatus(OrderStatus.CANCELLED);
        repo.updateOrder(order);
    }

    public void importOrdersFromCsv(String filePath,
                                    OrderCsvImporter importer,
                                    OrderCsvDtoApplier applier) {
        importer.importFrom(filePath).forEach(applier::apply);
    }

    public void exportOrdersToCsv(String filePath,
                                  OrderCsvExporter exporter) {
        exporter.exportTo(filePath, repo.findAllOrders());
    }
}
