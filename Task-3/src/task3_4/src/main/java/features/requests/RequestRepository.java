package features.requests;

import dao.jpa.impl.RequestJpaDao;
import features.books.Book;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RequestRepository {

    private final RequestJpaDao dao;

    public RequestRepository(RequestJpaDao dao) {
        this.dao = dao;
    }

    public void addRequest(Request request) {
        dao.create(request);
    }

    public Request findRequestById(long id) {
        return dao.findById(id).orElse(null);
    }

    public Request findRequestByBook(Book book) {
        if (book == null) return null;
        if (book.getId() == 0) return null;
        return dao.findByBookId(book.getId()).orElse(null);
    }

    public List<Request> findAllRequests() {
        return dao.findAll();
    }

    public void updateRequest(Request request) {
        dao.update(request);
    }

    public boolean deleteRequestById(long id) {
        return dao.deleteById(id);
    }

    public void restoreState(List<Request> requestState) {
    }
}
