package ru.senla.web.controller;

import features.orders.Order;
import features.orders.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.senla.web.dto.order.OrderDto;
import ru.senla.web.dto.order.OrderUpsertDto;
import ru.senla.web.mapper.OrderMapper;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderDto> getAll() {
        return orderService.getAllOrders().stream()
                .map(OrderMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public OrderDto getById(@PathVariable long id) {
        Order order = orderService.getOrderById(id);
        return OrderMapper.toDto(order);
    }

    @GetMapping("/by-customer")
    public List<OrderDto> getByCustomerId(@RequestParam long customerId) {
        return orderService.getOrdersByCustomerId(customerId).stream()
                .map(OrderMapper::toDto)
                .toList();
    }

    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody OrderUpsertDto dto) {
        orderService.createOrder(dto.getCustomerId(), dto.getBookIds());
        return ResponseEntity.status(201).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable long id,
                                       @Valid @RequestBody OrderUpsertDto dto) {
        orderService.updateOrder(id, dto.getCustomerId(), dto.getBookIds(), dto.getStatus());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Void> complete(@PathVariable long id) {
        orderService.completeOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable long id) {
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }
}