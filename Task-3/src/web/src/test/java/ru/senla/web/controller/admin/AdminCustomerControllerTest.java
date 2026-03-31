package ru.senla.web.controller.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.domain.CustomerNotFoundException;
import features.customers.Customer;
import features.customers.CustomerService;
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
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import ru.senla.web.dto.customer.CustomerUpsertDto;
import ru.senla.web.error.GlobalExceptionHandler;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminCustomerControllerTest {

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private AdminCustomerController adminCustomerController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Customer customer;
    private CustomerUpsertDto validDto;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.setMessageInterpolator(new ParameterMessageInterpolator());
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(adminCustomerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();

        customer = new Customer(
                1L,
                "Иван Иванов",
                "+79991234567",
                "ivan@example.com",
                "Москва"
        );

        validDto = new CustomerUpsertDto();
        validDto.setName("Иван Иванов");
        validDto.setPhone("+79991234567");
        validDto.setEmail("ivan@example.com");
        validDto.setAddress("Москва");
    }

    @Test
    void getAll_shouldReturnCustomers_whenCustomersExist() throws Exception {
        when(customerService.getAllCustomers()).thenReturn(List.of(customer));

        mockMvc.perform(get("/api/admin/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Иван Иванов"))
                .andExpect(jsonPath("$[0].email").value("ivan@example.com"));
    }

    @Test
    void getAll_shouldReturnEmptyList_whenCustomersDoNotExist() throws Exception {
        when(customerService.getAllCustomers()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getById_shouldReturnCustomer_whenCustomerExists() throws Exception {
        when(customerService.getCustomerById(1L)).thenReturn(customer);

        mockMvc.perform(get("/api/admin/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван Иванов"))
                .andExpect(jsonPath("$.email").value("ivan@example.com"));
    }

    @Test
    void getById_shouldReturn404_whenCustomerDoesNotExist() throws Exception {
        when(customerService.getCustomerById(1L))
                .thenThrow(new CustomerNotFoundException(1));

        mockMvc.perform(get("/api/admin/customers/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/customers/1"));
    }

    @Test
    void getByEmail_shouldReturnCustomer_whenCustomerExists() throws Exception {
        when(customerService.getCustomerByEmail("ivan@example.com")).thenReturn(customer);

        mockMvc.perform(get("/api/admin/customers/by-email")
                        .param("email", "ivan@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван Иванов"))
                .andExpect(jsonPath("$.email").value("ivan@example.com"));
    }

    @Test
    void getByEmail_shouldReturn404_whenCustomerDoesNotExist() throws Exception {
        when(customerService.getCustomerByEmail("missing@example.com"))
                .thenThrow(new CustomerNotFoundException(1));

        mockMvc.perform(get("/api/admin/customers/by-email")
                        .param("email", "missing@example.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/customers/by-email"));
    }

    @Test
    void create_shouldReturn201_whenDtoIsValid() throws Exception {
        doNothing().when(customerService).addCustomer(any());

        mockMvc.perform(post("/api/admin/customers")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(validDto)))
                .andExpect(status().isCreated());
    }

    @Test
    void create_shouldReturn400_whenDtoIsInvalid() throws Exception {
        CustomerUpsertDto invalidDto = new CustomerUpsertDto();
        invalidDto.setName("");
        invalidDto.setEmail("не почта");

        mockMvc.perform(post("/api/admin/customers")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/customers"));
    }

    @Test
    void update_shouldReturn204_whenDtoIsValid() throws Exception {
        doNothing().when(customerService).updateCustomer(any());

        mockMvc.perform(put("/api/admin/customers/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(validDto)))
                .andExpect(status().isNoContent());
    }

    @Test
    void update_shouldReturn404_whenCustomerDoesNotExist() throws Exception {
        doThrow(new CustomerNotFoundException(1)).when(customerService).updateCustomer(any());

        mockMvc.perform(put("/api/admin/customers/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(validDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/customers/1"));
    }

    @Test
    void delete_shouldReturn204_whenCustomerExists() throws Exception {
        doNothing().when(customerService).deleteCustomer(1L);

        mockMvc.perform(delete("/api/admin/customers/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturn404_whenCustomerDoesNotExist() throws Exception {
        doThrow(new CustomerNotFoundException(1)).when(customerService).deleteCustomer(1L);

        mockMvc.perform(delete("/api/admin/customers/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/customers/1"));
    }
}