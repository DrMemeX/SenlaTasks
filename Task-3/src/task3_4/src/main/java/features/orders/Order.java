package features.orders;

import common.status.OrderStatus;
import features.books.Book;
import features.customers.Customer;
import features.users.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order implements Serializable {
    private static final long serialVersionUID = 123L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToMany
    @JoinTable(
            name = "order_books",
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "book_id")
    )
    private List<Book> orderedBooks = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.NEW;

    @Column(name = "creation_date", nullable = false)
    private LocalDate creationDate = LocalDate.now();

    @Column(name = "completion_date")
    private LocalDate completionDate;

    @Column(name = "total_price", nullable = false)
    private double totalPrice = 0.0;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    protected Order() {
    }

    public Order(Customer customer) {
        this.customer = customer;
        this.status = OrderStatus.NEW;
        this.creationDate = LocalDate.now();
        this.completionDate = null;
        this.totalPrice = 0.0;
        this.orderedBooks = new ArrayList<>();
    }

    public Order(long id) {
        this.id = id;
        this.status = OrderStatus.NEW;
        this.creationDate = LocalDate.now();
        this.completionDate = null;
        this.totalPrice = 0.0;
        this.orderedBooks = new ArrayList<>();
    }

    public long getId() {
        return id;
    }
    public boolean isNew() {
        return id == 0;
    }
    public List<Book> getOrderedBooks() {
        return orderedBooks;
    }
    public OrderStatus getStatus() {
        return status;
    }
    public LocalDate getCreationDate() {
        return creationDate;
    }
    public LocalDate getCompletionDate() {
        return completionDate;
    }
    public double getTotalPrice() {
        return totalPrice;
    }
    public Customer getCustomer() {
        return customer;
    }
    public long getCustomerId() {
        return customer == null ? 0L : customer.getId();
    }
    public User getUser() {
        return user;
    }


    public void setId(long id) {
        this.id = id;
    }
    public void setOrderedBooks(List<Book> orderedBooks) {
        this.orderedBooks = orderedBooks == null ? new ArrayList<>() : orderedBooks;
    }
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
    public void setCreationDate(LocalDate creationDate) {
        this.creationDate = creationDate;
    }
    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    public void setUser(User user) {
        this.user = user;
    }

    public void addBook(Book book) {
        if (book == null) return;
        this.orderedBooks.add(book);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Заказ №").append(id).append("\n");
        sb.append("Дата: ").append(completionDate != null ? completionDate : "—").append("\n");
        sb.append("Статус: ").append(status).append("\n");

        String customerIdStr;
        try {
            long cid = (customer != null ? customer.getId() : 0L);
            customerIdStr = (cid == 0L ? "—" : String.valueOf(cid));
        } catch (RuntimeException ex) {
            customerIdStr = "—";
        }
        sb.append("Клиент ID: ").append(customerIdStr).append("\n");

        sb.append("Состав заказа:\n");
        try {
            if (orderedBooks == null || orderedBooks.isEmpty()) {
                sb.append(" — (пусто)\n");
            } else {
                for (Book book : orderedBooks) {
                    if (book == null) continue;
                    sb.append(" — ").append(book.getTitle())
                            .append(" — ").append(book.getAuthor())
                            .append(" (").append(book.getPrice()).append(" руб.)")
                            .append(" [").append(book.getStatus()).append("]\n");
                }
            }
        } catch (RuntimeException ex) {
            sb.append(" — (состав недоступен: заказ загружен без книг)\n");
        }

        sb.append("Итого: ").append(totalPrice).append(" руб.\n");
        return sb.toString();
    }
}
