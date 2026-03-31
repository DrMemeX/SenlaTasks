package features.books;

import common.status.BookStatus;
import exceptions.domain.BookNotFoundException;
import exceptions.domain.DomainException;
import features.requests.RequestService;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository repo;

    @Mock
    private RequestService requestService;

    @InjectMocks
    private BookService bookService;

    @Test
    void getAllBooks_shouldReturnAllBooks() {
        List<Book> books = List.of(
                createBook(1L, "Преступление и наказание", "Фёдор Достоевский"),
                createBook(2L, "Мастер и Маргарита", "Михаил Булгаков")
        );

        when(repo.findAllBooks()).thenReturn(books);

        List<Book> result = bookService.getAllBooks();

        assertEquals(2, result.size());
        assertEquals("Преступление и наказание", result.get(0).getTitle());
        assertEquals("Мастер и Маргарита", result.get(1).getTitle());
        verify(repo).findAllBooks();
    }

    @Test
    void getAllBooks_shouldReturnEmptyList_whenNoBooksExist() {
        when(repo.findAllBooks()).thenReturn(List.of());

        List<Book> result = bookService.getAllBooks();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repo).findAllBooks();
    }

    @Test
    void getBooksByIds_shouldReturnBooks_whenAllIdsExist() {
        List<Long> ids = List.of(1L, 2L);
        List<Book> books = List.of(
                createBook(1L, "Преступление и наказание", "Фёдор Достоевский"),
                createBook(2L, "Мастер и Маргарита", "Михаил Булгаков")
        );

        when(repo.findAllBooksByIds(ids)).thenReturn(books);

        List<Book> result = bookService.getBooksByIds(ids);

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(2L, result.get(1).getId());
        verify(repo).findAllBooksByIds(ids);
    }

    @Test
    void getBooksByIds_shouldThrowDomainException_whenIdsIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> bookService.getBooksByIds(null)
        );

        assertEquals("Список ID книг не может быть пустым", ex.getMessage());
        verify(repo, never()).findAllBooksByIds(any());
    }

    @Test
    void getBooksByIds_shouldThrowDomainException_whenIdsIsEmpty() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> bookService.getBooksByIds(List.of())
        );

        assertEquals("Список ID книг не может быть пустым", ex.getMessage());
        verify(repo, never()).findAllBooksByIds(any());
    }

    @Test
    void getBooksByIds_shouldThrowDomainException_whenSomeBooksAreMissing() {
        List<Long> ids = List.of(1L, 2L, 3L);
        List<Book> books = List.of(
                createBook(1L, "Преступление и наказание", "Фёдор Достоевский"),
                createBook(3L, "Отцы и дети", "Иван Тургенев")
        );

        when(repo.findAllBooksByIds(ids)).thenReturn(books);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> bookService.getBooksByIds(ids)
        );

        assertEquals("Книги с ID [2] не найдены", ex.getMessage());
        verify(repo).findAllBooksByIds(ids);
    }

    @Test
    void getBookById_shouldReturnBook_whenBookExists() {
        Book book = createBook(1L, "Преступление и наказание", "Фёдор Достоевский");

        when(repo.findBookById(1L)).thenReturn(book);

        Book result = bookService.getBookById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Преступление и наказание", result.getTitle());
        verify(repo).findBookById(1L);
    }

    @Test
    void getBookById_shouldThrowBookNotFoundException_whenBookDoesNotExist() {
        when(repo.findBookById(99L)).thenReturn(null);

        assertThrows(BookNotFoundException.class, () -> bookService.getBookById(99L));

        verify(repo).findBookById(99L);
    }

    @Test
    void getBookByTitle_shouldReturnBook_whenBookExists() {
        Book book = createBook(1L, "Преступление и наказание", "Фёдор Достоевский");

        when(repo.findBookByTitle("Преступление и наказание")).thenReturn(book);

        Book result = bookService.getBookByTitle("Преступление и наказание");

        assertNotNull(result);
        assertEquals("Преступление и наказание", result.getTitle());
        verify(repo).findBookByTitle("Преступление и наказание");
    }

    @Test
    void getBookByTitle_shouldThrowDomainException_whenTitleIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> bookService.getBookByTitle(null)
        );

        assertEquals("Ошибка: title=null", ex.getMessage());
        verify(repo, never()).findBookByTitle(any());
    }

    @Test
    void getBookByTitle_shouldThrowDomainException_whenBookDoesNotExist() {
        when(repo.findBookByTitle("Неизвестная книга")).thenReturn(null);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> bookService.getBookByTitle("Неизвестная книга")
        );

        assertEquals("Книга с названием \"Неизвестная книга\" не найдена.", ex.getMessage());
        verify(repo).findBookByTitle("Неизвестная книга");
    }

    @Test
    void getBookByTitleAndAuthor_shouldReturnBook_whenBookExists() {
        Book book = createBook(1L, "Преступление и наказание", "Фёдор Достоевский");

        when(repo.findBookByTitleAndAuthor("Преступление и наказание", "Фёдор Достоевский"))
                .thenReturn(book);

        Book result = bookService.getBookByTitleAndAuthor("Преступление и наказание", "Фёдор Достоевский");

        assertNotNull(result);
        assertEquals("Преступление и наказание", result.getTitle());
        assertEquals("Фёдор Достоевский", result.getAuthor());
        verify(repo).findBookByTitleAndAuthor("Преступление и наказание", "Фёдор Достоевский");
    }

    @Test
    void getBookByTitleAndAuthor_shouldThrowDomainException_whenTitleIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> bookService.getBookByTitleAndAuthor(null, "Фёдор Достоевский")
        );

        assertEquals("Ошибка: title=null", ex.getMessage());
        verify(repo, never()).findBookByTitleAndAuthor(any(), any());
    }

    @Test
    void getBookByTitleAndAuthor_shouldThrowDomainException_whenAuthorIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> bookService.getBookByTitleAndAuthor("Преступление и наказание", null)
        );

        assertEquals("Ошибка: author=null", ex.getMessage());
        verify(repo, never()).findBookByTitleAndAuthor(any(), any());
    }

    @Test
    void getBookByTitleAndAuthor_shouldThrowDomainException_whenBookDoesNotExist() {
        when(repo.findBookByTitleAndAuthor("Преступление и наказание", "Неизвестный автор"))
                .thenReturn(null);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> bookService.getBookByTitleAndAuthor("Преступление и наказание", "Неизвестный автор")
        );

        assertEquals(
                "Книга \"Преступление и наказание\" автора \"Неизвестный автор\" не найдена.",
                ex.getMessage()
        );
        verify(repo).findBookByTitleAndAuthor("Преступление и наказание", "Неизвестный автор");
    }

    @Test
    void addBook_shouldAddBookAndFulfillRequest() {
        Book book = createBook(0L, "Преступление и наказание", "Фёдор Достоевский");

        doNothing().when(repo).addBook(book);
        doNothing().when(requestService).fulfillRequest(book);

        assertDoesNotThrow(() -> bookService.addBook(book));

        verify(repo).addBook(book);
        verify(requestService).fulfillRequest(book);
    }

    @Test
    void addBook_shouldThrowDomainException_whenBookIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> bookService.addBook(null)
        );

        assertEquals("Ошибка: book=null", ex.getMessage());
        verify(repo, never()).addBook(any());
        verify(requestService, never()).fulfillRequest(any());
    }

    @Test
    void addBook_shouldStillSucceed_whenFulfillRequestThrowsException() {
        Book book = createBook(0L, "Преступление и наказание", "Фёдор Достоевский");

        doNothing().when(repo).addBook(book);
        doThrow(new RuntimeException("Ошибка обработки запроса")).when(requestService).fulfillRequest(book);

        assertDoesNotThrow(() -> bookService.addBook(book));

        verify(repo).addBook(book);
        verify(requestService).fulfillRequest(book);
    }

    @Test
    void updateBook_shouldUpdateExistingBook() {
        Book existing = createBook(1L, "Старое название", "Старый автор");
        Book incoming = new Book(
                1L,
                "Новое название",
                "Новый автор",
                999.99,
                BookStatus.AVAILABLE,
                LocalDate.of(2020, 1, 1),
                LocalDate.of(2024, 1, 1),
                "Обновлённое описание"
        );

        when(repo.findBookById(1L)).thenReturn(existing);

        assertDoesNotThrow(() -> bookService.updateBook(incoming));

        assertEquals("Новое название", existing.getTitle());
        assertEquals("Новый автор", existing.getAuthor());
        assertEquals(999.99, existing.getPrice());
        assertEquals(BookStatus.AVAILABLE, existing.getStatus());
        assertEquals(LocalDate.of(2020, 1, 1), existing.getReleaseDate());
        assertEquals(LocalDate.of(2024, 1, 1), existing.getAddedDate());
        assertEquals("Обновлённое описание", existing.getDescription());

        verify(repo).findBookById(1L);
        verify(repo).updateBook(existing);
    }

    @Test
    void updateBook_shouldThrowDomainException_whenBookIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> bookService.updateBook(null)
        );

        assertEquals("Ошибка: book=null", ex.getMessage());
        verify(repo, never()).findBookById(anyLong());
        verify(repo, never()).updateBook(any());
    }

    @Test
    void updateBook_shouldThrowDomainException_whenBookIdIsZero() {
        Book incoming = createBook(0L, "Преступление и наказание", "Фёдор Достоевский");

        DomainException ex = assertThrows(
                DomainException.class,
                () -> bookService.updateBook(incoming)
        );

        assertEquals("Ошибка: нельзя обновить книгу без id", ex.getMessage());
        verify(repo, never()).findBookById(anyLong());
        verify(repo, never()).updateBook(any());
    }

    @Test
    void updateBook_shouldThrowBookNotFoundException_whenBookDoesNotExist() {
        Book incoming = createBook(10L, "Преступление и наказание", "Фёдор Достоевский");

        when(repo.findBookById(10L)).thenReturn(null);

        assertThrows(BookNotFoundException.class, () -> bookService.updateBook(incoming));

        verify(repo).findBookById(10L);
        verify(repo, never()).updateBook(any());
    }

    @Test
    void deleteBook_shouldDeleteBook_whenBookExists() {
        when(repo.deleteBookById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> bookService.deleteBook(1L));

        verify(repo).deleteBookById(1L);
    }

    @Test
    void deleteBook_shouldThrowBookNotFoundException_whenBookDoesNotExist() {
        when(repo.deleteBookById(99L)).thenReturn(false);

        assertThrows(BookNotFoundException.class, () -> bookService.deleteBook(99L));

        verify(repo).deleteBookById(99L);
    }

    private Book createBook(long id, String title, String author) {
        return new Book(
                id,
                title,
                author,
                500.0,
                BookStatus.AVAILABLE,
                LocalDate.of(2020, 1, 1),
                LocalDate.of(2024, 1, 1),
                "Описание книги"
        );
    }
}