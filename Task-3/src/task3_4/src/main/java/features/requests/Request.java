package features.requests;

import features.books.Book;
import features.orders.Order;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.FetchType;
import jakarta.persistence.Column;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "requests")
public class Request implements Serializable {
    private static final long serialVersionUID = 1234L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "book_id")
    private Book book;

    @Column(nullable = false)
    private boolean resolved = false;

    @ManyToMany
    @JoinTable(
            name = "request_orders",
            joinColumns = @JoinColumn(name = "request_id"),
            inverseJoinColumns = @JoinColumn(name = "order_id")
    )
    private List<Order> waitingOrders = new ArrayList<>();

    public Request() { }

    public Request(Book book) {
        this.book = book;
        this.waitingOrders = new ArrayList<>();
        this.resolved = false;
    }

    public Request(long id, Book book) {
        this.id = id;
        this.book = book;
        this.waitingOrders = new ArrayList<>();
        this.resolved = false;
    }

    public long getId() {
        return id;
    }

    public boolean isNew() {
        return id == 0;
    }

    public long getBookId() {
        return book == null ? 0L : book.getId();
    }

    public Book getBook() {
        return book;
    }

    public List<Order> getWaitingOrders() {
        return waitingOrders;
    }

    public boolean isResolved() {
        return resolved;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public void addWaitingOrder(Order order) {
        if (order == null) return;
        waitingOrders.add(order);
    }

    public void setResolved(boolean resolved) {
        this.resolved = resolved;
    }

    public void resolve() {
        this.resolved = true;
    }

    @Override
    public String toString() {
        String title;
        String author;

        try {
            title = (book != null ? book.getTitle() : "—");
        } catch (RuntimeException ex) {
            title = "—";
        }
        try {
            author = (book != null ? book.getAuthor() : "—");
        } catch (RuntimeException ex) {
            author = "—";
        }

        int waitingCount;
        try {
            waitingCount = (waitingOrders == null ? 0 : waitingOrders.size());
        } catch (RuntimeException ex) {
            waitingCount = -1;
        }

        return String.format(
                "Запрос на книгу: «%s» (автор: %s)\nСтатус: %s\nКоличество заказов, ожидающих поступления книги: %s\n",
                title,
                author,
                resolved ? "Выполнен" : "Ожидает поступления",
                (waitingCount >= 0 ? String.valueOf(waitingCount) : "—")
        );
    }
}
