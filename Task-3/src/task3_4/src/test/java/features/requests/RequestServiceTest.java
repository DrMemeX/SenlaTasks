package features.requests;

import common.status.BookStatus;
import config.BookstoreConfig;
import exceptions.domain.DomainException;
import exceptions.domain.RequestNotFoundException;
import features.books.Book;
import features.books.BookRepository;
import features.customers.Customer;
import features.orders.Order;
import features.orders.OrderRepository;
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
class RequestServiceTest {

    @Mock
    private RequestRepository requestRepo;

    @Mock
    private BookRepository bookRepo;

    @Mock
    private OrderRepository orderRepo;

    @Mock
    private BookstoreConfig config;

    @InjectMocks
    private RequestService requestService;

    @Test
    void getAllRequests_shouldReturnAllRequests() {
        List<Request> requests = List.of(
                createRequest(1L, createBook(1L, "Мастер и Маргарита")),
                createRequest(2L, createBook(2L, "Преступление и наказание"))
        );

        when(requestRepo.findAllRequests()).thenReturn(requests);

        List<Request> result = requestService.getAllRequests();

        assertEquals(2, result.size());
        verify(requestRepo).findAllRequests();
    }

    @Test
    void getAllRequests_shouldReturnEmptyList_whenNoRequestsExist() {
        when(requestRepo.findAllRequests()).thenReturn(List.of());

        List<Request> result = requestService.getAllRequests();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(requestRepo).findAllRequests();
    }

    @Test
    void getAllRequestsWithDetails_shouldReturnRequests() {
        Book book = createBook(1L, "Мастер и Маргарита");
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(book));
        Request request = createRequest(1L, book);
        request.addWaitingOrder(order);

        when(requestRepo.findAllRequests()).thenReturn(List.of(request));

        List<Request> result = requestService.getAllRequestsWithDetails();

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getWaitingOrders().size());
        verify(requestRepo).findAllRequests();
    }

    @Test
    void getRequestById_shouldReturnRequest_whenRequestExists() {
        Request request = createRequest(1L, createBook(1L, "Мастер и Маргарита"));

        when(requestRepo.findRequestById(1L)).thenReturn(request);

        Request result = requestService.getRequestById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(requestRepo).findRequestById(1L);
    }

    @Test
    void getRequestById_shouldThrowRequestNotFoundException_whenRequestDoesNotExist() {
        when(requestRepo.findRequestById(99L)).thenReturn(null);

        assertThrows(RequestNotFoundException.class, () -> requestService.getRequestById(99L));

        verify(requestRepo).findRequestById(99L);
    }

    @Test
    void findRequestByBook_shouldReturnRequest_whenBookIsValid() {
        Book book = createBook(1L, "Мастер и Маргарита");
        Request request = createRequest(1L, book);

        when(requestRepo.findRequestByBook(book)).thenReturn(request);

        Request result = requestService.findRequestByBook(book);

        assertEquals(request, result);
        verify(requestRepo).findRequestByBook(book);
    }

    @Test
    void findRequestByBook_shouldThrowDomainException_whenBookIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.findRequestByBook(null)
        );

        assertEquals("Невозможно найти запрос: книга не указана.", ex.getMessage());
        verify(requestRepo, never()).findRequestByBook(any());
    }

    @Test
    void createOrAppendRequest_shouldCreateNewRequest_whenNoExistingRequest() {
        Book book = createBook(1L, "Редкая книга");
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(book));

        when(requestRepo.findRequestByBook(book)).thenReturn(null);

        Request result = requestService.createOrAppendRequest(book, order);

        assertNotNull(result);
        assertEquals(book, result.getBook());
        assertEquals(1, result.getWaitingOrders().size());
        assertEquals(order, result.getWaitingOrders().get(0));

        verify(requestRepo).findRequestByBook(book);
        verify(requestRepo).addRequest(any(Request.class));
        verify(requestRepo, never()).updateRequest(any());
    }

    @Test
    void createOrAppendRequest_shouldAppendOrder_whenRequestAlreadyExists() {
        Book book = createBook(1L, "Редкая книга");
        Order oldOrder = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(book));
        Order newOrder = createOrder(2L, createCustomer(2L, "Анна Смирнова"), List.of(book));

        Request existing = createRequest(1L, book);
        existing.addWaitingOrder(oldOrder);

        when(requestRepo.findRequestByBook(book)).thenReturn(existing);

        Request result = requestService.createOrAppendRequest(book, newOrder);

        assertEquals(existing, result);
        assertEquals(2, existing.getWaitingOrders().size());
        verify(requestRepo).findRequestByBook(book);
        verify(requestRepo).updateRequest(existing);
        verify(requestRepo, never()).addRequest(any());
    }

    @Test
    void createOrAppendRequest_shouldThrowDomainException_whenBookIsNull() {
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createBook(1L, "Книга")));

        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.createOrAppendRequest(null, order)
        );

        assertEquals("Невозможно создать запрос: книга не указана.", ex.getMessage());
        verify(requestRepo, never()).findRequestByBook(any());
    }

    @Test
    void createOrAppendRequest_shouldThrowDomainException_whenOrderIsNull() {
        Book book = createBook(1L, "Книга");

        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.createOrAppendRequest(book, null)
        );

        assertEquals("Невозможно создать запрос: заказ не указан.", ex.getMessage());
        verify(requestRepo, never()).findRequestByBook(any());
    }

    @Test
    void createOrAppendRequest_shouldThrowDomainException_whenBookIdIsZero() {
        Book book = createBook(0L, "Книга");
        Order order = createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(createBook(1L, "Обычная книга")));

        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.createOrAppendRequest(book, order)
        );

        assertEquals("Невозможно создать запрос: книга без id.", ex.getMessage());
        verify(requestRepo, never()).findRequestByBook(any());
    }

    @Test
    void createOrAppendRequest_shouldThrowDomainException_whenOrderIdIsZero() {
        Book book = createBook(1L, "Книга");
        Order order = createOrder(0L, createCustomer(1L, "Иван Петров"), List.of(book));

        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.createOrAppendRequest(book, order)
        );

        assertEquals("Невозможно создать запрос: заказ без id.", ex.getMessage());
        verify(requestRepo, never()).findRequestByBook(any());
    }

    @Test
    void updateRequest_shouldUpdateExistingRequest() {
        Book oldBook = createBook(1L, "Старая книга");
        Book newBook = createBook(2L, "Новая книга");

        Request existing = createRequest(1L, oldBook);
        existing.addWaitingOrder(createOrder(1L, createCustomer(1L, "Иван Петров"), List.of(oldBook)));

        Request incoming = createRequest(1L, newBook);
        incoming.setResolved(true);
        incoming.addWaitingOrder(createOrder(2L, createCustomer(2L, "Анна Смирнова"), List.of(newBook)));

        when(requestRepo.findRequestById(1L)).thenReturn(existing);

        assertDoesNotThrow(() -> requestService.updateRequest(incoming));

        assertEquals(newBook, existing.getBook());
        assertTrue(existing.isResolved());
        assertEquals(1, existing.getWaitingOrders().size());

        verify(requestRepo).findRequestById(1L);
        verify(requestRepo).updateRequest(existing);
    }

    @Test
    void updateRequest_shouldThrowDomainException_whenIncomingIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.updateRequest(null)
        );

        assertEquals("Невозможно обновить запрос: данные не указаны.", ex.getMessage());
        verify(requestRepo, never()).findRequestById(anyLong());
    }

    @Test
    void updateRequest_shouldThrowDomainException_whenIdIsZero() {
        Request incoming = createRequest(0L, createBook(1L, "Книга"));

        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.updateRequest(incoming)
        );

        assertEquals("Невозможно обновить запрос: id=0", ex.getMessage());
        verify(requestRepo, never()).findRequestById(anyLong());
    }

    @Test
    void updateRequest_shouldThrowRequestNotFoundException_whenRequestDoesNotExist() {
        Request incoming = createRequest(99L, createBook(1L, "Книга"));

        when(requestRepo.findRequestById(99L)).thenReturn(null);

        assertThrows(RequestNotFoundException.class, () -> requestService.updateRequest(incoming));

        verify(requestRepo).findRequestById(99L);
        verify(requestRepo, never()).updateRequest(any());
    }

    @Test
    void completeRequest_shouldResolveRequest_whenRequestExists() {
        Request request = createRequest(1L, createBook(1L, "Книга"));

        when(requestRepo.findRequestById(1L)).thenReturn(request);

        assertDoesNotThrow(() -> requestService.completeRequest(1L));

        assertTrue(request.isResolved());
        verify(requestRepo).updateRequest(request);
    }

    @Test
    void completeRequest_shouldThrowRequestNotFoundException_whenRequestDoesNotExist() {
        when(requestRepo.findRequestById(99L)).thenReturn(null);

        assertThrows(RequestNotFoundException.class, () -> requestService.completeRequest(99L));

        verify(requestRepo).findRequestById(99L);
    }

    @Test
    void completeRequest_shouldThrowDomainException_whenRequestAlreadyResolved() {
        Request request = createRequest(1L, createBook(1L, "Книга"));
        request.setResolved(true);

        when(requestRepo.findRequestById(1L)).thenReturn(request);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.completeRequest(1L)
        );

        assertEquals("Запрос ID=1 уже помечен как выполненный.", ex.getMessage());
        verify(requestRepo).findRequestById(1L);
        verify(requestRepo, never()).updateRequest(any());
    }

    @Test
    void fulfillRequest_shouldResolveRequestAndUpdateBook_whenEverythingIsValid() {
        Book book = createMissingBook(1L, "Редкая книга");
        Request request = createRequest(10L, book);

        when(config.isAutoResolveRequestsEnabled()).thenReturn(true);
        when(requestRepo.findRequestByBook(book)).thenReturn(request);

        assertDoesNotThrow(() -> requestService.fulfillRequest(book));

        assertTrue(request.isResolved());
        assertEquals(BookStatus.AVAILABLE, book.getStatus());

        verify(requestRepo).updateRequest(request);
        verify(bookRepo).updateBook(book);
    }

    @Test
    void fulfillRequest_shouldThrowDomainException_whenBookIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.fulfillRequest(null)
        );

        assertEquals("Невозможно выполнить запрос: книга не указана.", ex.getMessage());
        verify(config, never()).isAutoResolveRequestsEnabled();
    }

    @Test
    void fulfillRequest_shouldThrowDomainException_whenBookIdIsZero() {
        Book book = createMissingBook(0L, "Редкая книга");

        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.fulfillRequest(book)
        );

        assertEquals("Невозможно выполнить запрос: книга без id.", ex.getMessage());
        verify(config, never()).isAutoResolveRequestsEnabled();
    }

    @Test
    void fulfillRequest_shouldThrowDomainException_whenAutoResolveDisabled() {
        Book book = createMissingBook(1L, "Редкая книга");

        when(config.isAutoResolveRequestsEnabled()).thenReturn(false);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.fulfillRequest(book)
        );

        assertEquals(
                "Автоматическое выполнение запросов при поступлении книги отключено настройками приложения.",
                ex.getMessage()
        );
        verify(config).isAutoResolveRequestsEnabled();
        verify(requestRepo, never()).findRequestByBook(any());
    }

    @Test
    void fulfillRequest_shouldThrowDomainException_whenRequestNotFound() {
        Book book = createMissingBook(1L, "Редкая книга");

        when(config.isAutoResolveRequestsEnabled()).thenReturn(true);
        when(requestRepo.findRequestByBook(book)).thenReturn(null);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.fulfillRequest(book)
        );

        assertEquals("Для книги ID=1 нет активного запроса.", ex.getMessage());
        verify(requestRepo).findRequestByBook(book);
        verify(requestRepo, never()).updateRequest(any());
        verify(bookRepo, never()).updateBook(any());
    }

    @Test
    void fulfillRequest_shouldThrowDomainException_whenRequestAlreadyResolved() {
        Book book = createMissingBook(1L, "Редкая книга");
        Request request = createRequest(10L, book);
        request.setResolved(true);

        when(config.isAutoResolveRequestsEnabled()).thenReturn(true);
        when(requestRepo.findRequestByBook(book)).thenReturn(request);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> requestService.fulfillRequest(book)
        );

        assertEquals("Запрос ID=10 уже выполнен.", ex.getMessage());
        verify(requestRepo).findRequestByBook(book);
        verify(requestRepo, never()).updateRequest(any());
        verify(bookRepo, never()).updateBook(any());
    }

    @Test
    void setResolved_shouldUpdateResolvedFlag() {
        Request request = createRequest(1L, createBook(1L, "Книга"));

        when(requestRepo.findRequestById(1L)).thenReturn(request);

        assertDoesNotThrow(() -> requestService.setResolved(1L, true));

        assertTrue(request.isResolved());
        verify(requestRepo).findRequestById(1L);
        verify(requestRepo).updateRequest(request);
    }

    @Test
    void deleteRequest_shouldDeleteRequest_whenRequestExists() {
        when(requestRepo.deleteRequestById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> requestService.deleteRequest(1L));

        verify(requestRepo).deleteRequestById(1L);
    }

    @Test
    void deleteRequest_shouldThrowRequestNotFoundException_whenRequestDoesNotExist() {
        when(requestRepo.deleteRequestById(99L)).thenReturn(false);

        assertThrows(RequestNotFoundException.class, () -> requestService.deleteRequest(99L));

        verify(requestRepo).deleteRequestById(99L);
    }

    private Book createBook(long id, String title) {
        return new Book(
                id,
                title,
                "Русский автор",
                350.0,
                BookStatus.AVAILABLE,
                LocalDate.of(2020, 1, 1),
                LocalDate.of(2024, 1, 1),
                "Описание книги"
        );
    }

    private Book createMissingBook(long id, String title) {
        return new Book(
                id,
                title,
                "Русский автор",
                350.0,
                BookStatus.MISSING,
                LocalDate.of(2020, 1, 1),
                LocalDate.of(2024, 1, 1),
                "Описание книги"
        );
    }

    private Customer createCustomer(long id, String name) {
        return new Customer(id, name, "+79990000000", "client@mail.ru", "Москва");
    }

    private Order createOrder(long id, Customer customer, List<Book> books) {
        Order order = new Order(customer);
        order.setId(id);
        order.setOrderedBooks(books);
        order.setCreationDate(LocalDate.of(2026, 3, 31));
        order.setTotalPrice(books.stream().mapToDouble(Book::getPrice).sum());
        return order;
    }

    private Request createRequest(long id, Book book) {
        Request request = new Request();
        request.setId(id);
        request.setBook(book);
        request.setResolved(false);
        return request;
    }
}