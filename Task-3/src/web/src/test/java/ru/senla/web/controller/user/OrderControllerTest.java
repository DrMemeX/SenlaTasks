package ru.senla.web.controller.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import common.status.OrderStatus;
import exceptions.domain.OrderNotFoundException;
import features.orders.Order;
import features.orders.OrderService;
import features.users.User;
import features.users.UserService;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import ru.senla.web.dto.order.OrderUpsertDto;
import ru.senla.web.error.GlobalExceptionHandler;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private UserService userService;

    @InjectMocks
    private OrderController orderController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Authentication authentication;
    private User user;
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
                .standaloneSetup(orderController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();

        authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("ivan");

        user = new User();
        user.setId(1L);
        user.setUsername("ivan");

        order = new Order(1L);
        order.setStatus(OrderStatus.NEW);
        order.setCreationDate(LocalDate.of(2024, 1, 10));
        order.setCompletionDate(null);
        order.setTotalPrice(1500.0);
        order.setUser(user);

        validDto = new OrderUpsertDto();
        validDto.setCustomerId(1L);
        validDto.setBookIds(List.of(10L, 20L));
    }

    @Test
    void getMyOrders_shouldReturnOrders_whenUserAuthenticated() throws Exception {
        when(userService.getUserByUsername("ivan")).thenReturn(user);
        when(orderService.getOrdersByUserId(1L)).thenReturn(List.of(order));

        mockMvc.perform(get("/api/orders/my").principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].status").value("NEW"))
                .andExpect(jsonPath("$[0].totalPrice").value(1500.0));
    }

    @Test
    void getMyOrders_shouldReturn404_whenUserNotFound() throws Exception {
        when(userService.getUserByUsername("ivan"))
                .thenThrow(new RuntimeException("Пользователь не найден"));

        mockMvc.perform(get("/api/orders/my").principal(authentication))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void create_shouldReturn201_whenDtoIsValid() throws Exception {
        when(userService.getUserByUsername("ivan")).thenReturn(user);

        mockMvc.perform(post("/api/orders")
                        .principal(authentication)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(validDto)))
                .andExpect(status().isCreated());

        org.mockito.Mockito.verify(orderService)
                .createOrder(same(user), eq(1L), eq(List.of(10L, 20L)));
    }

    @Test
    void create_shouldReturn400_whenDtoIsInvalid() throws Exception {
        OrderUpsertDto invalidDto = new OrderUpsertDto();
        invalidDto.setCustomerId(null);
        invalidDto.setBookIds(List.of());

        mockMvc.perform(post("/api/orders")
                        .principal(authentication)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/orders"));
    }

    @Test
    void cancelMyOrder_shouldReturn204_whenOrderBelongsToUser() throws Exception {
        when(userService.getUserByUsername("ivan")).thenReturn(user);
        when(orderService.getOrderById(1L)).thenReturn(order);
        doNothing().when(orderService).cancelOrder(1L);

        mockMvc.perform(post("/api/orders/my/1/cancel").principal(authentication))
                .andExpect(status().isNoContent());
    }

    @Test
    void cancelMyOrder_shouldReturn403_whenOrderBelongsToAnotherUser() throws Exception {
        User anotherUser = new User();
        anotherUser.setId(999L);

        Order foreignOrder = new Order(1L);
        foreignOrder.setUser(anotherUser);

        when(userService.getUserByUsername("ivan")).thenReturn(user);
        when(orderService.getOrderById(1L)).thenReturn(foreignOrder);

        mockMvc.perform(post("/api/orders/my/1/cancel").principal(authentication))
                .andExpect(status().isForbidden());
    }

    @Test
    void cancelMyOrder_shouldReturn403_whenOrderHasNoUser() throws Exception {
        Order orderWithoutUser = new Order(1L);
        orderWithoutUser.setUser(null);

        when(userService.getUserByUsername("ivan")).thenReturn(user);
        when(orderService.getOrderById(1L)).thenReturn(orderWithoutUser);

        mockMvc.perform(post("/api/orders/my/1/cancel").principal(authentication))
                .andExpect(status().isForbidden());
    }

    @Test
    void cancelMyOrder_shouldReturn404_whenOrderDoesNotExist() throws Exception {
        when(userService.getUserByUsername("ivan")).thenReturn(user);
        when(orderService.getOrderById(1L))
                .thenThrow(new OrderNotFoundException(1));

        mockMvc.perform(post("/api/orders/my/1/cancel").principal(authentication))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/orders/my/1/cancel"));
    }
}