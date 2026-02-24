package features.books;

import cvs.applier.BookCsvDtoApplier;
import cvs.exporter.BookCsvExporter;
import cvs.importer.BookCsvImporter;
import exceptions.domain.BookNotFoundException;
import exceptions.domain.DomainException;
import features.requests.RequestService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository repo;
    private final RequestService requestService;

    public BookService(BookRepository repo, RequestService requestService) {
        this.repo = repo;
        this.requestService = requestService;
    }

    public BookRepository getBookRepository() {
        return repo;
    }

    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return repo.findAllBooks();
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new DomainException("Список ID книг не может быть пустым");
        }
        List<Book> books = repo.findAllBooksByIds(ids);
        if (books.size() != ids.size()) {
            List<Long> foundIds = books.stream().map(Book::getId).toList();
            List<Long> missingIds = ids.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();
            throw new DomainException("Книги с ID " + missingIds + " не найдены");
        }
        return books;
    }

    @Transactional(readOnly = true)
    public Book getBookById(long id) {
        Book book = repo.findBookById(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    @Transactional(readOnly = true)
    public Book getBookByTitle(String title) {
        if (title == null) throw new DomainException("Ошибка: title=null");

        Book book = repo.findBookByTitle(title);
        if (book == null) {
            throw new DomainException("Книга с названием \"" + title + "\" не найдена.");
        }
        return book;
    }

    @Transactional(readOnly = true)
    public Book getBookByTitleAndAuthor(String title, String author) {
        if (title == null) throw new DomainException("Ошибка: title=null");
        if (author == null) throw new DomainException("Ошибка: author=null");

        Book book = repo.findBookByTitleAndAuthor(title, author);
        if (book == null) {
            throw new DomainException("Книга \"" + title + "\" автора \"" + author + "\" не найдена.");
        }
        return book;
    }

    @Transactional
    public void addBook(Book book) {
        if (book == null) throw new DomainException("Ошибка: book=null");

        repo.addBook(book);
        try {
            requestService.fulfillRequest(book);
        } catch (RuntimeException ignored) { }
    }

    @Transactional
    public void updateBook(Book incoming) {
        if (incoming == null) throw new DomainException("Ошибка: book=null");
        if (incoming.getId() == 0) throw new DomainException("Ошибка: нельзя обновить книгу без id");

        Book existing = repo.findBookById(incoming.getId());
        if (existing == null) {
            throw new BookNotFoundException(incoming.getId());
        }

        existing.setTitle(incoming.getTitle());
        existing.setAuthor(incoming.getAuthor());
        existing.setPrice(incoming.getPrice());
        existing.setStatus(incoming.getStatus());
        existing.setReleaseDate(incoming.getReleaseDate());
        existing.setAddedDate(incoming.getAddedDate());
        existing.setDescription(incoming.getDescription());

        repo.updateBook(existing);
    }

    @Transactional
    public void deleteBook(long id) {
        boolean removed = repo.deleteBookById(id);
        if (!removed) {
            throw new BookNotFoundException(id);
        }
    }

    public void importBooksFromCsv(String filePath,
                                   BookCsvImporter importer,
                                   BookCsvDtoApplier applier) {
        List<BookCsvDto> dtos = importer.importFrom(filePath);
        for (BookCsvDto dto : dtos) {
            applier.apply(dto);
        }
    }

    public void exportBooksToCsv(String filePath,
                                 BookCsvExporter exporter) {
        exporter.exportTo(filePath, repo.findAllBooks());
    }
}
