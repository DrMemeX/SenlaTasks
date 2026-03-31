package ru.senla.web.controller.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import exceptions.domain.RequestNotFoundException;
import features.books.Book;
import features.books.BookService;
import features.requests.Request;
import features.requests.RequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.senla.web.dto.request.RequestUpsertDto;
import ru.senla.web.error.GlobalExceptionHandler;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminRequestControllerTest {

    @Mock
    private RequestService requestService;

    @Mock
    private BookService bookService;

    @InjectMocks
    private AdminRequestController adminRequestController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Book book;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders
                .standaloneSetup(adminRequestController)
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

    private Request buildRequest() {
        Request request = new Request(book);
        request.setId(1L);
        request.setResolved(false);
        return request;
    }

    @Test
    void getAll_shouldReturnRequests_whenRequestsExist() throws Exception {
        when(requestService.getAllRequestsWithDetails()).thenReturn(List.of(buildRequest()));

        mockMvc.perform(get("/api/admin/requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].resolved").value(false))
                .andExpect(jsonPath("$[0].book.id").value(1))
                .andExpect(jsonPath("$[0].book.title").value("1984"));
    }

    @Test
    void getAll_shouldReturnEmptyList_whenRequestsDoNotExist() throws Exception {
        when(requestService.getAllRequestsWithDetails()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getById_shouldReturnRequest_whenRequestExists() throws Exception {
        when(requestService.getRequestById(1L)).thenReturn(buildRequest());

        mockMvc.perform(get("/api/admin/requests/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.resolved").value(false))
                .andExpect(jsonPath("$.book.id").value(1));
    }

    @Test
    void getById_shouldReturn404_whenRequestDoesNotExist() throws Exception {
        when(requestService.getRequestById(1L))
                .thenThrow(new RequestNotFoundException(1));

        mockMvc.perform(get("/api/admin/requests/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/requests/1"));
    }

    @Test
    void getByBookId_shouldReturnRequest_whenRequestExists() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(book);
        when(requestService.findRequestByBook(book)).thenReturn(buildRequest());

        mockMvc.perform(get("/api/admin/requests/by-book")
                        .param("bookId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.book.id").value(1))
                .andExpect(jsonPath("$.book.title").value("1984"));
    }

    @Test
    void getByBookId_shouldReturn404_whenRequestDoesNotExist() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(book);
        when(requestService.findRequestByBook(book)).thenReturn(null);

        mockMvc.perform(get("/api/admin/requests/by-book")
                        .param("bookId", "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void update_shouldReturn204_whenResolvedProvided() throws Exception {
        RequestUpsertDto dto = new RequestUpsertDto();
        dto.setResolved(true);

        doNothing().when(requestService).setResolved(1L, true);

        mockMvc.perform(patch("/api/admin/requests/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNoContent());
    }

    @Test
    void update_shouldReturn204_whenResolvedIsNull() throws Exception {
        RequestUpsertDto dto = new RequestUpsertDto();

        mockMvc.perform(patch("/api/admin/requests/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturn204_whenRequestExists() throws Exception {
        doNothing().when(requestService).deleteRequest(1L);

        mockMvc.perform(delete("/api/admin/requests/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturn404_whenRequestDoesNotExist() throws Exception {
        doThrow(new RequestNotFoundException(1)).when(requestService).deleteRequest(1L);

        mockMvc.perform(delete("/api/admin/requests/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/requests/1"));
    }
}