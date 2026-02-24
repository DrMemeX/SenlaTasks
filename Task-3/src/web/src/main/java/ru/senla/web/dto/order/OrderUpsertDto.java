package ru.senla.web.dto.order;

import common.status.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OrderUpsertDto {
    @NotNull(message = "Customer ID must not be null")
    @Positive(message = "Customer ID must be positive")
    private Long customerId;

    @NotNull(message = "Book IDs list must not be null")
    @Size(min = 1, message = "At least one book must be selected")
    private List<@Positive Long> bookIds;

    private OrderStatus status;

    public Long getCustomerId() {
        return customerId;
    }
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public List<Long> getBookIds() {
        return bookIds;
    }
    public void setBookIds(List<Long> bookIds) {
        this.bookIds = bookIds;
    }

    public OrderStatus getStatus() {
        return status;
    }
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}