package ru.senla.web.controller.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import common.status.OrderStatus;
import exceptions.domain.OrderNotFoundException;
import features.orders.Order;
import features.orders.OrderService;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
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
import ru.senla.web.dto.order.OrderUpsertDto;
import ru.senla.web.error.GlobalExceptionHandler;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminOrderControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private AdminOrderController adminOrderController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Order order;
    private OrderUpsertDto validDto;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.setMessageInterpolator(new ParameterMessageInterpolator());
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(adminOrderController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();

        order = new Order(1L);
        order.setStatus(OrderStatus.NEW);
        order.setCreationDate(LocalDate.of(2024, 1, 10));
        order.setCompletionDate(null);
        order.setTotalPrice(1500.0);

        validDto = new OrderUpsertDto();
        validDto.setCustomerId(1L);
        validDto.setBookIds(List.of(10L, 20L));
        validDto.setStatus(OrderStatus.NEW);
    }

    @Test
    void getAll_shouldReturnOrders_whenOrdersExist() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].status").value("NEW"))
                .andExpect(jsonPath("$[0].totalPrice").value(1500.0));
    }

    @Test
    void getAll_shouldReturnEmptyList_whenOrdersDoNotExist() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getById_shouldReturnOrder_whenOrderExists() throws Exception {
        when(orderService.getOrderById(1L)).thenReturn(order);

        mockMvc.perform(get("/api/admin/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("NEW"));
    }

    @Test
    void getById_shouldReturn404_whenOrderDoesNotExist() throws Exception {
        when(orderService.getOrderById(1L))
                .thenThrow(new OrderNotFoundException(1));

        mockMvc.perform(get("/api/admin/orders/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/orders/1"));
    }

    @Test
    void getByCustomerId_shouldReturnOrders_whenOrdersExist() throws Exception {
        when(orderService.getOrdersByCustomerId(1L)).thenReturn(List.of(order));

        mockMvc.perform(get("/api/admin/orders/by-customer")
                        .param("customerId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].status").value("NEW"));
    }

    @Test
    void getByCustomerId_shouldReturnEmptyList_whenOrdersDoNotExist() throws Exception {
        when(orderService.getOrdersByCustomerId(999L)).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/orders/by-customer")
                        .param("customerId", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void update_shouldReturn204_whenDtoIsValid() throws Exception {
        doNothing().when(orderService)
                .updateOrder(1L, 1L, List.of(10L, 20L), OrderStatus.NEW);

        mockMvc.perform(put("/api/admin/orders/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(validDto)))
                .andExpect(status().isNoContent());
    }

    @Test
    void update_shouldReturn400_whenDtoIsInvalid() throws Exception {
        OrderUpsertDto invalidDto = new OrderUpsertDto();
        invalidDto.setCustomerId(null);
        invalidDto.setBookIds(List.of());

        mockMvc.perform(put("/api/admin/orders/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/orders/1"));
    }

    @Test
    void delete_shouldReturn204_whenOrderExists() throws Exception {
        doNothing().when(orderService).deleteOrder(1L);

        mockMvc.perform(delete("/api/admin/orders/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturn404_whenOrderDoesNotExist() throws Exception {
        doThrow(new OrderNotFoundException(1)).when(orderService).deleteOrder(1L);

        mockMvc.perform(delete("/api/admin/orders/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/orders/1"));
    }

    @Test
    void complete_shouldReturn204_whenOrderExists() throws Exception {
        doNothing().when(orderService).completeOrder(1L);

        mockMvc.perform(post("/api/admin/orders/1/complete"))
                .andExpect(status().isNoContent());
    }

    @Test
    void complete_shouldReturn404_whenOrderDoesNotExist() throws Exception {
        doThrow(new OrderNotFoundException(1)).when(orderService).completeOrder(1L);

        mockMvc.perform(post("/api/admin/orders/1/complete"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/orders/1/complete"));
    }

    @Test
    void cancel_shouldReturn204_whenOrderExists() throws Exception {
        doNothing().when(orderService).cancelOrder(1L);

        mockMvc.perform(post("/api/admin/orders/1/cancel"))
                .andExpect(status().isNoContent());
    }

    @Test
    void cancel_shouldReturn404_whenOrderDoesNotExist() throws Exception {
        doThrow(new OrderNotFoundException(1)).when(orderService).cancelOrder(1L);

        mockMvc.perform(post("/api/admin/orders/1/cancel"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/admin/orders/1/cancel"));
    }
}