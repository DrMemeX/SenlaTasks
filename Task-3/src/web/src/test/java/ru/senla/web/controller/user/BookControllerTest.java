package ru.senla.web.controller.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import exceptions.domain.BookNotFoundException;
import features.books.Book;
import features.books.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.senla.web.error.GlobalExceptionHandler;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController bookController;

    private MockMvc mockMvc;

    private Book book;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders
                .standaloneSetup(bookController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();

        book = new Book(
                1L,
                "1984",
                "Джордж Оруэлл",
                500.0,
                null,
                LocalDate.of(1949, 6, 8),
                LocalDate.of(2024, 1, 1),
                "Антиутопия"
        );
    }

    @Test
    void getAll_shouldReturnBooks_whenBooksExist() throws Exception {
        when(bookService.getAllBooks()).thenReturn(List.of(book));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("1984"))
                .andExpect(jsonPath("$[0].author").value("Джордж Оруэлл"))
                .andExpect(jsonPath("$[0].price").value(500.0))
                .andExpect(jsonPath("$[0].description").value("Антиутопия"));
    }

    @Test
    void getAll_shouldReturnEmptyList_whenBooksDoNotExist() throws Exception {
        when(bookService.getAllBooks()).thenReturn(List.of());

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getById_shouldReturnBook_whenBookExists() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(book);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("1984"))
                .andExpect(jsonPath("$.author").value("Джордж Оруэлл"));
    }

    @Test
    void getById_shouldReturn404_whenBookDoesNotExist() throws Exception {
        when(bookService.getBookById(1L))
                .thenThrow(new BookNotFoundException(1));

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/books/1"));
    }

    @Test
    void getByTitle_shouldReturnBook_whenBookExists() throws Exception {
        when(bookService.getBookByTitle("1984")).thenReturn(book);

        mockMvc.perform(get("/api/books/by-title").param("title", "1984"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("1984"));
    }

    @Test
    void getByTitle_shouldReturn404_whenBookDoesNotExist() throws Exception {
        when(bookService.getBookByTitle("Неизвестная книга"))
                .thenThrow(new BookNotFoundException(1));

        mockMvc.perform(get("/api/books/by-title").param("title", "Неизвестная книга"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/books/by-title"));
    }

    @Test
    void getByTitleAndAuthor_shouldReturnBook_whenBookExists() throws Exception {
        when(bookService.getBookByTitleAndAuthor("1984", "Джордж Оруэлл")).thenReturn(book);

        mockMvc.perform(get("/api/books/by-title-author")
                        .param("title", "1984")
                        .param("author", "Джордж Оруэлл"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("1984"))
                .andExpect(jsonPath("$.author").value("Джордж Оруэлл"));
    }

    @Test
    void getByTitleAndAuthor_shouldReturn404_whenBookDoesNotExist() throws Exception {
        when(bookService.getBookByTitleAndAuthor("Неизвестная книга", "Неизвестный автор"))
                .thenThrow(new BookNotFoundException(1));

        mockMvc.perform(get("/api/books/by-title-author")
                        .param("title", "Неизвестная книга")
                        .param("author", "Неизвестный автор"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/books/by-title-author"));
    }
}