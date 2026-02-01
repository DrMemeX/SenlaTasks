package dao.jpa.impl;

import di.annotation.Component;
import di.annotation.Singleton;
import exceptions.dao.DaoException;
import features.books.Book;
import features.orders.Order;
import jakarta.persistence.EntityManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@Singleton
public class OrderJpaDao extends AbstractJpaDao<Order, Long> {

    public OrderJpaDao() {
        super(Order.class);
    }

    @Override
    protected Order createInternal(EntityManager em, Order entity) {
        if (entity == null) throw new DaoException("Ошибка: order=null");
        if (entity.getCustomer() == null) throw new DaoException("Ошибка: customer=null (нельзя создать заказ без клиента)");

        validateBooksHaveId(entity);
        entity.setCustomer(ensureManagedCustomer(em, entity));

        List<Book> books = entity.getOrderedBooks();
        if (books == null) books = new ArrayList<>();

        List<Book> refs = new ArrayList<>(books.size());
        for (Book b : books) {
            if (b == null) continue;
            refs.add(em.getReference(Book.class, b.getId()));
        }
        entity.setOrderedBooks(refs);

        em.persist(entity);
        em.flush();
        return entity;
    }

    @Override
    protected Optional<Order> findByIdInternal(EntityManager em, Long id) {
        List<Order> list = em.createQuery(
                        "select distinct o from Order o " +
                                "left join fetch o.orderedBooks " +
                                "left join fetch o.customer " +
                                "where o.id = :id",
                        Order.class
                )
                .setParameter("id", id)
                .getResultList();

        if (list.isEmpty()) return Optional.empty();
        return Optional.of(list.get(0));
    }

    @Override
    protected List<Order> findAllInternal(EntityManager em) {
        return em.createQuery(
                        "select distinct o from Order o " +
                                "left join fetch o.orderedBooks " +
                                "left join fetch o.customer " +
                                "order by o.id",
                        Order.class
                )
                .getResultList();
    }

    @Override
    protected Order updateInternal(EntityManager em, Order entity) {
        if (entity == null) throw new DaoException("Ошибка: order=null");
        if (entity.isNew()) throw new DaoException("Ошибка: нельзя обновить заказ без id");

        Order managed = em.find(Order.class, entity.getId());
        if (managed == null) throw new DaoException("Заказ не найден для обновления, id=" + entity.getId());

        managed.setStatus(entity.getStatus());
        managed.setCreationDate(entity.getCreationDate());
        managed.setCompletionDate(entity.getCompletionDate());
        managed.setTotalPrice(entity.getTotalPrice());

        if (entity.getCustomer() == null) throw new DaoException("Ошибка: customer=null (нельзя обновить заказ без клиента)");
        managed.setCustomer(ensureManagedCustomer(em, entity));

        List<Book> newBooks = entity.getOrderedBooks();
        if (newBooks == null) newBooks = new ArrayList<>();

        validateBooksHaveId(entity);

        managed.getOrderedBooks().clear();
        for (Book b : newBooks) {
            if (b == null) continue;
            Book ref = em.getReference(Book.class, b.getId());
            managed.addBook(ref);
        }

        return managed;
    }

    @Override
    protected boolean deleteByIdInternal(EntityManager em, Long id) {
        Order managed = em.find(Order.class, id);
        if (managed == null) return false;

        managed.getOrderedBooks().clear();
        em.remove(managed);
        return true;
    }

    private void validateBooksHaveId(Order order) {
        List<Book> books = order.getOrderedBooks();
        if (books == null) return;
        for (Book b : books) {
            if (b == null) continue;
            if (b.getId() == 0) {
                throw new DaoException("Нельзя привязать к заказу книгу без id (в БД её нет): " + b);
            }
        }
    }

    private features.customers.Customer ensureManagedCustomer(EntityManager em, Order entity) {
        long customerId = entity.getCustomer().getId();
        if (customerId == 0) {
            throw new DaoException("Нельзя привязать заказ к клиенту без id (в БД его нет): " + entity.getCustomer());
        }
        return em.getReference(features.customers.Customer.class, customerId);
    }
}
