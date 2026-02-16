package features.books;

import common.status.BookStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "books")
public class Book implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 255)
    private String author;

    @Column(nullable = false)
    private double price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookStatus status;

    @Column(name = "release_date")
    private LocalDate releaseDate;

    @Column(name = "added_date")
    private LocalDate addedDate;

    @Column(columnDefinition = "text")
    private String description;

    protected Book() { }

    public Book(String title,
                String author,
                double price,
                BookStatus status,
                LocalDate releaseDate,
                LocalDate addedDate,
                String description) {

        this.title = title;
        this.author = author;
        this.price = price;
        this.status = status;
        this.releaseDate = releaseDate;
        this.addedDate = addedDate;
        this.description = description;
    }

    public Book(long id,
                String title,
                String author,
                double price,
                BookStatus status,
                LocalDate releaseDate,
                LocalDate addedDate,
                String description) {
        this.id = id;

        this.title = title;
        this.author = author;
        this.price = price;
        this.status = status;
        this.releaseDate = releaseDate;
        this.addedDate = addedDate;
        this.description = description;
    }

    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }

    public boolean isNew() {
        return id == 0;
    }

    public String getTitle() {
        return title;
    }
    public String getAuthor() {
        return author;
    }
    public double getPrice() {
        return price;
    }
    public BookStatus getStatus() {
        return status;
    }
    public LocalDate getReleaseDate() {
        return releaseDate;
    }
    public LocalDate getAddedDate() {
        return addedDate;
    }
    public String getDescription() {
        return description;
    }

    public void setTitle(String title) {
        this.title = title;
    }
    public void setAuthor(String author) {
        this.author = author;
    }
    public void setPrice(double price) {
        this.price = price;
    }
    public void setStatus(BookStatus status) {
        this.status = status;
    }
    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }
    public void setAddedDate(LocalDate addedDate) {
        this.addedDate = addedDate;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return String.format(
                "Книга #%d: «%s»\nАвтор: %s\nЦена: %.2f руб.\nСтатус: %s\n",
                id, title, author, price, status
        );
    }
}
