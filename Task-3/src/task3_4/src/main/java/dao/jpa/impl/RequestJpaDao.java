package dao.jpa.impl;

import di.annotation.Component;
import di.annotation.Singleton;
import exceptions.dao.DaoException;
import features.books.Book;
import features.orders.Order;
import features.requests.Request;
import jakarta.persistence.EntityManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@Singleton
public class RequestJpaDao extends AbstractJpaDao<Request, Long> {

    public RequestJpaDao() {
        super(Request.class);
    }

    @Override
    protected Request createInternal(EntityManager em, Request entity) {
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
        em.flush();
        return entity;
    }

    @Override
    protected Optional<Request> findByIdInternal(EntityManager em, Long id) {
        List<Request> list = em.createQuery(
                        "select distinct r from Request r " +
                                "left join fetch r.book " +
                                "left join fetch r.waitingOrders " +
                                "where r.id = :id",
                        Request.class
                )
                .setParameter("id", id)
                .getResultList();

        if (list.isEmpty()) return Optional.empty();
        return Optional.of(list.get(0));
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

        try {
            return tx.inTransaction(em -> findByBookIdInternal(em, bookId));
        } catch (DaoException e) {
            throw e;
        } catch (Exception e) {
            throw new DaoException("Ошибка чтения запроса по bookId=" + bookId, e);
        }
    }

    public Optional<Request> findByBookId(EntityManager em, Long bookId) {
        if (em == null) throw new DaoException("Ошибка: entityManager=null");
        if (bookId == null) throw new DaoException("Ошибка: bookId=null");
        if (bookId <= 0) throw new DaoException("Ошибка: bookId некорректен: " + bookId);
        return findByBookIdInternal(em, bookId);
    }

    private Optional<Request> findByBookIdInternal(EntityManager em, Long bookId) {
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

        if (list.isEmpty()) return Optional.empty();
        return Optional.of(list.get(0));
    }

    @Override
    protected Request updateInternal(EntityManager em, Request entity) {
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
    protected boolean deleteByIdInternal(EntityManager em, Long id) {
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
