package features.books;

import dao.jpa.impl.BookJpaDao;
import di.annotation.Component;
import di.annotation.Inject;
import di.annotation.Singleton;
import jakarta.persistence.EntityManager;

import java.util.List;

@Component
@Singleton
public class BookRepository {

    @Inject
    private BookJpaDao dao;


    public List<Book> findAllBooks() {
        return dao.findAll();
    }

    public List<Book> findAllBooks(EntityManager em) {
        return dao.findAll(em);
    }

    public Book findBookById(long id) {
        return dao.findById(id).orElse(null);
    }

    public Book findBookById(EntityManager em, long id) {
        return dao.findById(em, id).orElse(null);
    }

    public Book findBookByTitle(String title) {
        return dao.findByTitle(title).orElse(null);
    }

    public Book findBookByTitle(EntityManager em, String title) {
        return dao.findByTitle(em, title).orElse(null);
    }

    public Book findBookByTitleAndAuthor(String title, String author) {
        return dao.findByTitleAndAuthor(title, author).orElse(null);
    }

    public Book findBookByTitleAndAuthor(EntityManager em, String title, String author) {
        return dao.findByTitleAndAuthor(em, title, author).orElse(null);
    }

    public void addBook(Book book) {
        dao.create(book);
    }

    public void addBook(EntityManager em, Book book) {
        dao.create(em, book);
    }

    public void updateBook(Book book) {
        dao.update(book);
    }

    public void updateBook(EntityManager em, Book book) {
        dao.update(em, book);
    }

    public boolean deleteBookById(long id) {
        return dao.deleteById(id);
    }

    public boolean deleteBookById(EntityManager em, long id) {
        return dao.deleteById(em, id);
    }

    public void restoreState(List<Book> bookState) {
    }
}
