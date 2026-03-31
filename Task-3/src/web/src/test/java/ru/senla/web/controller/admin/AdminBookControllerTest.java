package ru.senla.web.controller.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import common.status.BookStatus;
import exceptions.domain.BookNotFoundException;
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
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import ru.senla.web.dto.book.BookUpsertDto;
import ru.senla.web.error.GlobalExceptionHandler;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminBookControllerTest {

    @Mock
    private BookService bookService;

    @InjectMocks
    private AdminBookController adminBookController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private BookUpsertDto validDto;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(adminBookController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();

        validDto = new BookUpsertDto();
        validDto.setTitle("Мастер и Маргарита");
        validDto.setAuthor("Михаил Булгаков");
        validDto.setPrice(700.0);
        validDto.setStatus(BookStatus.AVAILABLE);
        validDto.setReleaseDate(LocalDate.of(1967, 1, 1));
        validDto.setAddedDate(LocalDate.of(2024, 1, 1));
        validDto.setDescription("Роман");
    }

    @Test
    void add_shouldReturn201_whenDtoIsValid() throws Exception {
        doNothing().when(bookService).addBook(any());

        mockMvc.perform(post("/api/admin/books")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(validDto)))
                .andExpect(status().isCreated());
    }

    @Test
    void add_shouldReturn400_whenBodyIsInvalid() throws Exception {
        BookUpsertDto invalidDto = new BookUpsertDto();
        invalidDto.setTitle("");
        invalidDto.setAuthor("");
        invalidDto.setPrice(-1.0);
        invalidDto.setStatus(null);

        mockMvc.perform(post("/api/admin/books")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/books"));
    }

    @Test
    void update_shouldReturn204_whenDtoIsValid() throws Exception {
        doNothing().when(bookService).updateBook(any());

        mockMvc.perform(put("/api/admin/books/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(validDto)))
                .andExpect(status().isNoContent());
    }

    @Test
    void update_shouldReturn404_whenBookDoesNotExist() throws Exception {
        doThrow(new BookNotFoundException(1)).when(bookService).updateBook(any());

        mockMvc.perform(put("/api/admin/books/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(validDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/books/1"));
    }

    @Test
    void delete_shouldReturn204_whenBookExists() throws Exception {
        doNothing().when(bookService).deleteBook(1L);

        mockMvc.perform(delete("/api/admin/books/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturn404_whenBookDoesNotExist() throws Exception {
        doThrow(new BookNotFoundException(1)).when(bookService).deleteBook(1L);

        mockMvc.perform(delete("/api/admin/books/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/books/1"));
    }
}