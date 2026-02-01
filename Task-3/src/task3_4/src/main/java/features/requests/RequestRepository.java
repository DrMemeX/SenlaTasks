package features.requests;

import dao.jpa.impl.RequestJpaDao;
import di.annotation.Component;
import di.annotation.Inject;
import di.annotation.Singleton;
import features.books.Book;
import jakarta.persistence.EntityManager;

import java.util.List;

@Component
@Singleton
public class RequestRepository {

    @Inject
    private RequestJpaDao dao;

    public void addRequest(Request request) {
        dao.create(request);
    }

    public void addRequest(EntityManager em, Request request) {
        dao.create(em, request);
    }

    public Request findRequestById(long id) {
        return dao.findById(id).orElse(null);
    }

    public Request findRequestById(EntityManager em, long id) {
        return dao.findById(em, id).orElse(null);
    }

    public Request findRequestByBook(Book book) {
        if (book == null) return null;
        if (book.getId() == 0) return null;
        return dao.findByBookId(book.getId()).orElse(null);
    }

    public Request findRequestByBook(EntityManager em, Book book) {
        if (book == null || book.getId() == 0) return null;
        return dao.findByBookId(em, book.getId()).orElse(null);
    }

    public List<Request> findAllRequests() {
        return dao.findAll();
    }

    public void updateRequest(Request request) {
        dao.update(request);
    }

    public void updateRequest(EntityManager em, Request request) {
        dao.update(em, request);
    }

    public boolean deleteRequestById(long id) {
        return dao.deleteById(id);
    }

    public boolean deleteRequestById(EntityManager em, long id) {
        return dao.deleteById(em, id);
    }

    public void restoreState(List<Request> requestState) {
    }
}
