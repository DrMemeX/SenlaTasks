package ru.senla.web.controller.user;

import features.orders.Order;
import features.orders.OrderService;
import features.users.User;
import features.users.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.senla.web.dto.order.OrderDto;
import ru.senla.web.dto.order.OrderUpsertDto;
import ru.senla.web.mapper.OrderMapper;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping("/my")
    public ResponseEntity<List<OrderDto>> getMyOrders(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);

        List<OrderDto> orders = orderService.getOrdersByUserId(user.getId()).stream()
                .map(OrderMapper::toDto)
                .toList();

        return ResponseEntity.ok(orders);
    }

    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody OrderUpsertDto dto,
                                       Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);

        orderService.createOrder(user, dto.getCustomerId(), dto.getBookIds());
        return ResponseEntity.status(201).build();
    }

    @PostMapping("/my/{id}/cancel")
    public ResponseEntity<Void> cancelMyOrder(@PathVariable long id,
                                              Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);

        Order order = orderService.getOrderById(id);

        if (order.getUser() == null || order.getUser().getId() == null ||
                !order.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).build();
        }

        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }
}