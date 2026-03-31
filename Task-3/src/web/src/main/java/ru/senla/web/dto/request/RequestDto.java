package ru.senla.web.dto.request;

import ru.senla.web.dto.book.BookDto;
import ru.senla.web.dto.order.OrderDto;

import java.util.List;

public class RequestDto {
    private long id;
    private boolean resolved;
    private BookDto book;
    private List<OrderDto> waitingOrders;

    public RequestDto() {
    }

    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }

    public boolean isResolved() {
        return resolved;
    }
    public void setResolved(boolean resolved) {
        this.resolved = resolved;
    }

    public BookDto getBook() {
        return book;
    }
    public void setBook(BookDto book) {
        this.book = book;
    }

    public List<OrderDto> getWaitingOrders() {
        return waitingOrders;
    }
    public void setWaitingOrders(List<OrderDto> waitingOrders) {
        this.waitingOrders = waitingOrders;
    }
}