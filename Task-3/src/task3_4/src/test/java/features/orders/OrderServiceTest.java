package features.orders;

import common.status.BookStatus;
import common.status.OrderStatus;
import exceptions.domain.DomainException;
import exceptions.domain.InvalidOrderStateException;
import exceptions.domain.OrderNotFoundException;
import features.books.Book;
import features.books.BookService;
import features.customers.Customer;
import features.customers.CustomerService;
import features.requests.RequestService;
import features.users.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository repo;

    @Mock
    private RequestService requestService;

    @Mock
    private CustomerService customerService;

    @Mock
    private BookService bookService;

    @InjectMocks
    private OrderService orderService;

    @Test
    void getAllOrders_shouldReturnAllOrders() {
        List<Order> orders = List.of(
                createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Мастер и Маргарита"))),
                createOrder(2L, createCustomer(2L, "Анна Смирнова"), List.of(createAvailableBook(2L, "Преступление и наказание")))
        );

        when(repo.findAllOrders()).thenReturn(orders);

        List<Order> result = orderService.getAllOrders();

        assertEquals(2, result.size());
        verify(repo).findAllOrders();
    }

    @Test
    void getAllOrders_shouldReturnEmptyList_whenNoOrdersExist() {
        when(repo.findAllOrders()).thenReturn(List.of());

        List<Order> result = orderService.getAllOrders();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repo).findAllOrders();
    }

    @Test
    void getOrderById_shouldReturnOrder_whenOrderExists() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Мастер и Маргарита")));

        when(repo.findOrderById(1L)).thenReturn(order);

        Order result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(repo).findOrderById(1L);
    }

    @Test
    void getOrderById_shouldThrowOrderNotFoundException_whenOrderDoesNotExist() {
        when(repo.findOrderById(99L)).thenReturn(null);

        assertThrows(OrderNotFoundException.class, () -> orderService.getOrderById(99L));

        verify(repo).findOrderById(99L);
    }

    @Test
    void getOrdersByCustomerId_shouldReturnOrders() {
        List<Order> orders = List.of(
                createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Мастер и Маргарита")))
        );

        when(repo.findOrdersByCustomerId(1L)).thenReturn(orders);

        List<Order> result = orderService.getOrdersByCustomerId(1L);

        assertEquals(1, result.size());
        verify(repo).findOrdersByCustomerId(1L);
    }

    @Test
    void getOrdersByUserId_shouldReturnOrders_whenUserIdIsValid() {
        List<Order> orders = List.of(
                createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Мастер и Маргарита")))
        );

        when(repo.findOrdersByUserId(5L)).thenReturn(orders);

        List<Order> result = orderService.getOrdersByUserId(5L);

        assertEquals(1, result.size());
        verify(repo).findOrdersByUserId(5L);
    }

    @Test
    void getOrdersByUserId_shouldThrowDomainException_whenUserIdIsInvalid() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> orderService.getOrdersByUserId(0L)
        );

        assertEquals("Некорректный id пользователя: 0", ex.getMessage());
        verify(repo, never()).findOrdersByUserId(anyLong());
    }

    @Test
    void createOrder_withBooksAndCustomer_shouldCreateOrder() {
        Customer customer = createCustomer(1L, "Иван Петров");
        List<Book> books = List.of(
                createAvailableBook(1L, "Мастер и Маргарита"),
                createAvailableBook(2L, "Преступление и наказание")
        );

        Order result = orderService.createOrder(books, customer);

        assertNotNull(result);
        assertEquals(customer, result.getCustomer());
        assertEquals(2, result.getOrderedBooks().size());
        assertEquals(OrderStatus.NEW, result.getStatus());
        assertEquals(700.0, result.getTotalPrice());

        verify(repo).addOrder(any(Order.class));
        verify(requestService, never()).createOrAppendRequest(any(), any());
    }

    @Test
    void createOrder_withBooksAndCustomer_shouldCreateRequestForMissingBook() {
        Customer customer = createCustomer(1L, "Иван Петров");
        Book missingBook = createMissingBook(2L, "Редкая книга");
        List<Book> books = List.of(
                createAvailableBook(1L, "Мастер и Маргарита"),
                missingBook
        );

        Order result = orderService.createOrder(books, customer);

        assertNotNull(result);
        assertEquals(2, result.getOrderedBooks().size());

        verify(repo).addOrder(any(Order.class));
        verify(requestService).createOrAppendRequest(any(Book.class), any(Order.class));
    }

    @Test
    void createOrder_withBooksAndCustomer_shouldThrowDomainException_whenCustomerIsNull() {
        List<Book> books = List.of(createAvailableBook(1L, "Мастер и Маргарита"));

        DomainException ex = assertThrows(
                DomainException.class,
                () -> orderService.createOrder(books, null)
        );

        assertEquals("Невозможно создать заказ: покупатель не указан.", ex.getMessage());
        verify(repo, never()).addOrder(any());
    }

    @Test
    void createOrder_withBooksAndCustomer_shouldThrowDomainException_whenBooksListIsNull() {
        Customer customer = createCustomer(1L, "Иван Петров");

        DomainException ex = assertThrows(
                DomainException.class,
                () -> orderService.createOrder(null, customer)
        );

        assertEquals("Невозможно создать заказ: список книг пуст.", ex.getMessage());
        verify(repo, never()).addOrder(any());
    }

    @Test
    void createOrder_withBooksAndCustomer_shouldThrowDomainException_whenBooksListIsEmpty() {
        Customer customer = createCustomer(1L, "Иван Петров");

        DomainException ex = assertThrows(
                DomainException.class,
                () -> orderService.createOrder(List.of(), customer)
        );

        assertEquals("Невозможно создать заказ: список книг пуст.", ex.getMessage());
        verify(repo, never()).addOrder(any());
    }

    @Test
    void createOrder_withBooksAndCustomer_shouldThrowDomainException_whenBooksContainNull() {
        Customer customer = createCustomer(1L, "Иван Петров");

        List<Book> books = new java.util.ArrayList<>();
        books.add(createAvailableBook(1L, "Мастер и Маргарита"));
        books.add(null);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> orderService.createOrder(books, customer)
        );

        assertEquals("Невозможно создать заказ: обнаружена некорректная книга в списке.", ex.getMessage());
        verify(repo, never()).addOrder(any());
    }

    @Test
    void createOrder_withUser_shouldCreateOrder() {
        User user = createUser(10L);
        Customer customer = createCustomer(1L, "Иван Петров");
        List<Book> books = List.of(
                createAvailableBook(1L, "Мастер и Маргарита"),
                createAvailableBook(2L, "Преступление и наказание")
        );

        when(customerService.getCustomerById(1L)).thenReturn(customer);
        when(bookService.getBooksByIds(List.of(1L, 2L))).thenReturn(books);

        Order result = orderService.createOrder(user, 1L, List.of(1L, 2L));

        assertNotNull(result);
        assertEquals(user, result.getUser());
        assertEquals(customer, result.getCustomer());
        assertEquals(2, result.getOrderedBooks().size());
        assertEquals(700.0, result.getTotalPrice());

        verify(customerService).getCustomerById(1L);
        verify(bookService).getBooksByIds(List.of(1L, 2L));
        verify(repo).addOrder(any(Order.class));
    }

    @Test
    void createOrder_withUser_shouldThrowDomainException_whenUserIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> orderService.createOrder((User) null, 1L, List.of(1L, 2L))
        );

        assertEquals("Пользователь не аутентифицирован.", ex.getMessage());
        verify(repo, never()).addOrder(any());
    }

    @Test
    void createOrder_withUser_shouldThrowDomainException_whenUserIdIsNull() {
        User user = new User();
        user.setId(null);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> orderService.createOrder(user, 1L, List.of(1L, 2L))
        );

        assertEquals("Пользователь не аутентифицирован.", ex.getMessage());
        verify(repo, never()).addOrder(any());
    }

    @Test
    void createOrder_withUser_shouldThrowDomainException_whenUserIdIsInvalid() {
        User user = createUser(0L);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> orderService.createOrder(user, 1L, List.of(1L, 2L))
        );

        assertEquals("Пользователь не аутентифицирован.", ex.getMessage());
        verify(repo, never()).addOrder(any());
    }

    @Test
    void updateOrder_withIncomingOrder_shouldUpdateExistingOrder() {
        Customer oldCustomer = createCustomer(1L, "Старый клиент");
        Customer newCustomer = createCustomer(2L, "Новый клиент");

        Order existing = createOrder(1L, oldCustomer, List.of(createAvailableBook(1L, "Старая книга")));
        Order incoming = createOrder(1L, newCustomer, List.of(createAvailableBook(2L, "Новая книга")));
        incoming.setStatus(OrderStatus.COMPLETED);
        incoming.setCompletionDate(LocalDate.of(2026, 3, 31));
        incoming.setTotalPrice(900.0);

        when(repo.findOrderById(1L)).thenReturn(existing);

        assertDoesNotThrow(() -> orderService.updateOrder(incoming));

        assertEquals(newCustomer, existing.getCustomer());
        assertEquals(1, existing.getOrderedBooks().size());
        assertEquals(OrderStatus.COMPLETED, existing.getStatus());
        assertEquals(LocalDate.of(2026, 3, 31), existing.getCompletionDate());
        assertEquals(900.0, existing.getTotalPrice());

        verify(repo).findOrderById(1L);
        verify(repo).updateOrder(existing);
    }

    @Test
    void updateOrder_withIncomingOrder_shouldThrowDomainException_whenIncomingIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> orderService.updateOrder((Order) null)
        );

        assertEquals("Невозможно обновить заказ: данные не указаны.", ex.getMessage());
        verify(repo, never()).findOrderById(anyLong());
    }

    @Test
    void updateOrder_withIncomingOrder_shouldThrowDomainException_whenIdIsZero() {
        Order incoming = createOrder(0L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Книга")));

        DomainException ex = assertThrows(
                DomainException.class,
                () -> orderService.updateOrder(incoming)
        );

        assertEquals("Невозможно обновить заказ: id=0", ex.getMessage());
        verify(repo, never()).findOrderById(anyLong());
    }

    @Test
    void updateOrder_withIncomingOrder_shouldThrowOrderNotFoundException_whenOrderDoesNotExist() {
        Order incoming = createOrder(99L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Книга")));

        when(repo.findOrderById(99L)).thenReturn(null);

        assertThrows(OrderNotFoundException.class, () -> orderService.updateOrder(incoming));

        verify(repo).findOrderById(99L);
        verify(repo, never()).updateOrder(any());
    }

    @Test
    void updateOrder_withFields_shouldUpdateCustomerBooksAndStatus() {
        Order existing = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Старая книга")));
        Customer newCustomer = createCustomer(2L, "Анна Смирнова");
        List<Book> newBooks = List.of(
                createAvailableBook(2L, "Новая книга 1"),
                createAvailableBook(3L, "Новая книга 2")
        );

        when(repo.findOrderById(1L)).thenReturn(existing);
        when(customerService.getCustomerById(2L)).thenReturn(newCustomer);
        when(bookService.getBooksByIds(List.of(2L, 3L))).thenReturn(newBooks);

        assertDoesNotThrow(() -> orderService.updateOrder(1L, 2L, List.of(2L, 3L), OrderStatus.COMPLETED));

        assertEquals(newCustomer, existing.getCustomer());
        assertEquals(2, existing.getOrderedBooks().size());
        assertEquals(OrderStatus.COMPLETED, existing.getStatus());
        assertNotNull(existing.getCompletionDate());
        assertEquals(700.0, existing.getTotalPrice());

        verify(repo).updateOrder(existing);
    }

    @Test
    void attachCustomer_shouldAttachCustomer() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Книга")));
        Customer newCustomer = createCustomer(2L, "Анна Смирнова");

        when(repo.findOrderById(1L)).thenReturn(order);

        assertDoesNotThrow(() -> orderService.attachCustomer(1L, newCustomer));

        assertEquals(newCustomer, order.getCustomer());
        verify(repo).findOrderById(1L);
        verify(repo).updateOrder(order);
    }

    @Test
    void attachCustomer_shouldThrowOrderNotFoundException_whenOrderDoesNotExist() {
        when(repo.findOrderById(99L)).thenReturn(null);

        assertThrows(OrderNotFoundException.class, () -> orderService.attachCustomer(99L, createCustomer(1L, "Иван Петров")));

        verify(repo).findOrderById(99L);
        verify(repo, never()).updateOrder(any());
    }

    @Test
    void attachCustomer_shouldThrowDomainException_whenCustomerIsNull() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Книга")));

        when(repo.findOrderById(1L)).thenReturn(order);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> orderService.attachCustomer(1L, null)
        );

        assertEquals("Невозможно привязать к заказу пустого клиента.", ex.getMessage());
        verify(repo).findOrderById(1L);
        verify(repo, never()).updateOrder(any());
    }

    @Test
    void deleteOrder_shouldDeleteOrder_whenOrderExists() {
        when(repo.deleteOrderById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> orderService.deleteOrder(1L));

        verify(repo).deleteOrderById(1L);
    }

    @Test
    void deleteOrder_shouldThrowOrderNotFoundException_whenOrderDoesNotExist() {
        when(repo.deleteOrderById(99L)).thenReturn(false);

        assertThrows(OrderNotFoundException.class, () -> orderService.deleteOrder(99L));

        verify(repo).deleteOrderById(99L);
    }

    @Test
    void completeOrder_shouldCompleteOrder_whenOrderIsValid() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(
                createAvailableBook(1L, "Мастер и Маргарита"),
                createAvailableBook(2L, "Преступление и наказание")
        ));
        order.setStatus(OrderStatus.NEW);

        when(repo.findOrderById(1L)).thenReturn(order);

        assertDoesNotThrow(() -> orderService.completeOrder(1L));

        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertNotNull(order.getCompletionDate());
        verify(repo).updateOrder(order);
    }

    @Test
    void completeOrder_shouldThrowOrderNotFoundException_whenOrderDoesNotExist() {
        when(repo.findOrderById(99L)).thenReturn(null);

        assertThrows(OrderNotFoundException.class, () -> orderService.completeOrder(99L));

        verify(repo).findOrderById(99L);
    }

    @Test
    void completeOrder_shouldThrowInvalidOrderStateException_whenOrderAlreadyCompleted() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Книга")));
        order.setStatus(OrderStatus.COMPLETED);

        when(repo.findOrderById(1L)).thenReturn(order);

        assertThrows(InvalidOrderStateException.class, () -> orderService.completeOrder(1L));

        verify(repo).findOrderById(1L);
        verify(repo, never()).updateOrder(any());
    }

    @Test
    void completeOrder_shouldThrowInvalidOrderStateException_whenOrderCancelled() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Книга")));
        order.setStatus(OrderStatus.CANCELLED);

        when(repo.findOrderById(1L)).thenReturn(order);

        assertThrows(InvalidOrderStateException.class, () -> orderService.completeOrder(1L));

        verify(repo).findOrderById(1L);
        verify(repo, never()).updateOrder(any());
    }

    @Test
    void completeOrder_shouldThrowInvalidOrderStateException_whenOrderHasNoBooks() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of());
        order.setStatus(OrderStatus.NEW);

        when(repo.findOrderById(1L)).thenReturn(order);

        assertThrows(InvalidOrderStateException.class, () -> orderService.completeOrder(1L));

        verify(repo).findOrderById(1L);
        verify(repo, never()).updateOrder(any());
    }

    @Test
    void completeOrder_shouldThrowInvalidOrderStateException_whenOrderHasMissingBooks() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(
                createAvailableBook(1L, "Обычная книга"),
                createMissingBook(2L, "Редкая книга")
        ));
        order.setStatus(OrderStatus.NEW);

        when(repo.findOrderById(1L)).thenReturn(order);

        assertThrows(InvalidOrderStateException.class, () -> orderService.completeOrder(1L));

        verify(repo).findOrderById(1L);
        verify(repo, never()).updateOrder(any());
    }

    @Test
    void cancelOrder_shouldCancelOrder_whenOrderIsValid() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Книга")));
        order.setStatus(OrderStatus.NEW);

        when(repo.findOrderById(1L)).thenReturn(order);

        assertDoesNotThrow(() -> orderService.cancelOrder(1L));

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        verify(repo).updateOrder(order);
    }

    @Test
    void cancelOrder_shouldThrowOrderNotFoundException_whenOrderDoesNotExist() {
        when(repo.findOrderById(99L)).thenReturn(null);

        assertThrows(OrderNotFoundException.class, () -> orderService.cancelOrder(99L));

        verify(repo).findOrderById(99L);
    }

    @Test
    void cancelOrder_shouldThrowInvalidOrderStateException_whenOrderAlreadyCompleted() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Книга")));
        order.setStatus(OrderStatus.COMPLETED);

        when(repo.findOrderById(1L)).thenReturn(order);

        assertThrows(InvalidOrderStateException.class, () -> orderService.cancelOrder(1L));

        verify(repo).findOrderById(1L);
        verify(repo, never()).updateOrder(any());
    }

    @Test
    void cancelOrder_shouldThrowInvalidOrderStateException_whenOrderAlreadyCancelled() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createAvailableBook(1L, "Книга")));
        order.setStatus(OrderStatus.CANCELLED);

        when(repo.findOrderById(1L)).thenReturn(order);

        assertThrows(InvalidOrderStateException.class, () -> orderService.cancelOrder(1L));

        verify(repo).findOrderById(1L);
        verify(repo, never()).updateOrder(any());
    }

    private Customer createCustomer(long id, String name) {
        return new Customer(id, name, "+79990000000", "client@mail.ru", "Москва");
    }

    private Book createAvailableBook(long id, String title) {
        return new Book(id, title, "Русский автор", 350.0, BookStatus.AVAILABLE,
                LocalDate.of(2020, 1, 1), LocalDate.of(2024, 1, 1), "Описание книги");
    }

    private Book createMissingBook(long id, String title) {
        return new Book(id, title, "Русский автор", 350.0, BookStatus.MISSING,
                LocalDate.of(2020, 1, 1), LocalDate.of(2024, 1, 1), "Описание книги");
    }

    private Order createOrder(long id, Customer customer, List<Book> books) {
        Order order = new Order();
        order.setId(id);
        order.setCustomer(customer);
        order.setOrderedBooks(books);
        order.setStatus(OrderStatus.NEW);
        order.setCreationDate(LocalDate.of(2026, 3, 31));
        order.setCompletionDate(null);
        order.setTotalPrice(books.stream().mapToDouble(Book::getPrice).sum());
        return order;
    }

    private User createUser(Long id) {
        User user = new User();
        user.setId(id);
        return user;
    }
}