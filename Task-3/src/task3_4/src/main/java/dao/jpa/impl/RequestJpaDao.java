package dao.jpa.impl;

import exceptions.dao.DaoException;
import features.books.Book;
import features.orders.Order;
import features.requests.Request;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class RequestJpaDao extends AbstractJpaDao<Request, Long> {

    public RequestJpaDao() {
        super(Request.class);
    }

    @Override
    public Request create(Request entity) {
        if (entity == null) throw new DaoException("Ошибка: request=null");

        if (entity.getBook() != null) {
            ensureBookHasId(entity.getBook());
            entity.setBook(em.getReference(Book.class, entity.getBook().getId()));
        }

        List<Order> orders = entity.getWaitingOrders();
        if (orders == null) orders = new ArrayList<>();

        List<Order> refs = new ArrayList<>(orders.size());
        for (Order o : orders) {
            if (o == null) continue;
            ensureOrderHasId(o);
            refs.add(em.getReference(Order.class, o.getId()));
        }

        entity.getWaitingOrders().clear();
        entity.getWaitingOrders().addAll(refs);

        em.persist(entity);
        return entity;
    }

    @Override
    public Optional<Request> findById(Long id) {
        if (id == null) throw new DaoException("Ошибка: id=null");

        List<Request> list = em.createQuery(
                        "select distinct r from Request r " +
                                "left join fetch r.book " +
                                "left join fetch r.waitingOrders " +
                                "where r.id = :id",
                        Request.class
                )
                .setParameter("id", id)
                .getResultList();

        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    protected List<Request> findAllInternal(EntityManager em) {
        return em.createQuery(
                        "select distinct r from Request r " +
                                "left join fetch r.book " +
                                "left join fetch r.waitingOrders " +
                                "order by r.id",
                        Request.class
                )
                .getResultList();
    }

    public Optional<Request> findByBookId(Long bookId) {
        if (bookId == null) throw new DaoException("Ошибка: bookId=null");
        if (bookId <= 0) throw new DaoException("Ошибка: bookId некорректен: " + bookId);

        List<Request> list = em.createQuery(
                        "select distinct r from Request r " +
                                "left join fetch r.book " +
                                "left join fetch r.waitingOrders " +
                                "where r.book.id = :bookId " +
                                "order by r.id",
                        Request.class
                )
                .setParameter("bookId", bookId)
                .setMaxResults(1)
                .getResultList();

        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public Request update(Request entity) {
        if (entity == null) throw new DaoException("Ошибка: request=null");
        if (entity.isNew()) throw new DaoException("Ошибка: нельзя обновить request без id");

        Request managed = em.find(Request.class, entity.getId());
        if (managed == null) throw new DaoException("Request не найден для обновления, id=" + entity.getId());

        managed.setResolved(entity.isResolved());

        if (entity.getBook() == null) {
            managed.setBook(null);
        } else {
            ensureBookHasId(entity.getBook());
            managed.setBook(em.getReference(Book.class, entity.getBook().getId()));
        }

        List<Order> newOrders = entity.getWaitingOrders();
        if (newOrders == null) newOrders = new ArrayList<>();

        managed.getWaitingOrders().clear();
        for (Order o : newOrders) {
            if (o == null) continue;
            ensureOrderHasId(o);
            managed.getWaitingOrders().add(em.getReference(Order.class, o.getId()));
        }

        return managed;
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) throw new DaoException("Ошибка: id=null");

        Request managed = em.find(Request.class, id);
        if (managed == null) return false;

        managed.getWaitingOrders().clear();
        em.remove(managed);
        return true;
    }

    private void ensureBookHasId(Book b) {
        if (b.getId() == 0) {
            throw new DaoException("Нельзя привязать к запросу книгу без id (в БД её нет): " + b);
        }
    }

    private void ensureOrderHasId(Order o) {
        if (o.getId() == 0) {
            throw new DaoException("Нельзя привязать к запросу заказ без id (order.id=0)");
        }
    }
}
