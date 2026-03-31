package ru.senla.web.dto.order;

import common.status.OrderStatus;
import ru.senla.web.dto.book.BookDto;
import ru.senla.web.dto.customer.CustomerDto;

import java.time.LocalDate;
import java.util.List;

public class OrderDto {
    private long id;
    private OrderStatus status;
    private LocalDate creationDate;
    private LocalDate completionDate;
    private double totalPrice;
    private CustomerDto customer;
    private List<BookDto> books;

    public OrderDto() {
    }

    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }

    public OrderStatus getStatus() {
        return status;
    }
    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }
    public void setCreationDate(LocalDate creationDate) {
        this.creationDate = creationDate;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }
    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }

    public double getTotalPrice() {
        return totalPrice;
    }
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public CustomerDto getCustomer() {
        return customer;
    }
    public void setCustomer(CustomerDto customer) {
        this.customer = customer;
    }

    public List<BookDto> getBooks() {
        return books;
    }
    public void setBooks(List<BookDto> books) {
        this.books = books;
    }
}