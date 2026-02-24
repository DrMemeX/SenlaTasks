package features.books;

import dao.jpa.impl.BookJpaDao;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BookRepository {

    private final BookJpaDao dao;

    public BookRepository(BookJpaDao dao) {
        this.dao = dao;
    }

    public List<Book> findAllBooks() {
        return dao.findAll();
    }

    public List<Book> findAllBooksByIds(List<Long> ids) {
        return dao.findAllByIds(ids);
    }

    public Book findBookById(long id) {
        return dao.findById(id).orElse(null);
    }

    public Book findBookByTitle(String title) {
        return dao.findByTitle(title).orElse(null);
    }

    public Book findBookByTitleAndAuthor(String title, String author) {
        return dao.findByTitleAndAuthor(title, author).orElse(null);
    }

    public void addBook(Book book) {
        dao.create(book);
    }

    public void updateBook(Book book) {
        dao.update(book);
    }

    public boolean deleteBookById(long id) {
        return dao.deleteById(id);
    }

    public void restoreState(List<Book> bookState) {
    }
}
