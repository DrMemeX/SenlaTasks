package ru.senla.web.mapper;

import features.orders.Order;
import ru.senla.web.dto.order.OrderDto;

import java.util.stream.Collectors;

public final class OrderMapper {
    private OrderMapper() {
    }

    public static OrderDto toDto(Order order) {
        if (order == null) return null;
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setStatus(order.getStatus());
        dto.setCreationDate(order.getCreationDate());
        dto.setCompletionDate(order.getCompletionDate());
        dto.setTotalPrice(order.getTotalPrice());

        if (order.getCustomer() != null) {
            dto.setCustomer(CustomerMapper.toDto(order.getCustomer()));
        }

        if (order.getOrderedBooks() != null) {
            dto.setBooks(order.getOrderedBooks().stream()
                    .map(BookMapper::toDto)
                    .collect(Collectors.toList()));
        }

        return dto;
    }
}