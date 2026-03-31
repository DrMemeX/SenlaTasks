package dao.jpa.impl;

import exceptions.dao.DaoException;
import features.books.Book;
import features.orders.Order;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderJpaDao extends AbstractJpaDao<Order, Long> {

    public OrderJpaDao() {
        super(Order.class);
    }

    @Override
    public Order create(Order entity) {
        if (entity == null) throw new DaoException("Ошибка: order=null");
        if (entity.getCustomer() == null) {
            throw new DaoException("Ошибка: customer=null (нельзя создать заказ без клиента)");
        }

        validateBooksHaveId(entity);
        entity.setCustomer(ensureManagedCustomer(entity));

        if (entity.getUser() != null) {
            entity.setUser(em.getReference(features.users.User.class, entity.getUser().getId()));
        }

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
    public Optional<Order> findById(Long id) {
        if (id == null) throw new DaoException("Ошибка: id=null");

        List<Order> list = em.createQuery(
                        "select distinct o from Order o " +
                                "left join fetch o.orderedBooks " +
                                "left join fetch o.customer " +
                                "where o.id = :id",
                        Order.class
                )
                .setParameter("id", id)
                .getResultList();

        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<Order> findByCustomerId(long customerId) {
        return em.createQuery(
                        "SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.orderedBooks LEFT JOIN FETCH o.customer WHERE o.customer.id = :customerId ORDER BY o.id",
                        Order.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }

    public List<Order> findByUserId(long userId) {
        return em.createQuery(
                        "select distinct o from Order o " +
                                "left join fetch o.orderedBooks " +
                                "left join fetch o.customer " +
                                "where o.user.id = :userId " +
                                "order by o.id",
                        Order.class
                )
                .setParameter("userId", userId)
                .getResultList();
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
    public Order update(Order entity) {
        if (entity == null) throw new DaoException("Ошибка: order=null");
        if (entity.isNew()) throw new DaoException("Ошибка: нельзя обновить заказ без id");

        Order managed = em.find(Order.class, entity.getId());
        if (managed == null) {
            throw new DaoException("Заказ не найден для обновления, id=" + entity.getId());
        }

        managed.setStatus(entity.getStatus());
        managed.setCreationDate(entity.getCreationDate());
        managed.setCompletionDate(entity.getCompletionDate());
        managed.setTotalPrice(entity.getTotalPrice());

        if (entity.getCustomer() == null) {
            throw new DaoException("Ошибка: customer=null (нельзя обновить заказ без клиента)");
        }
        managed.setCustomer(ensureManagedCustomer(entity));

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
    public boolean deleteById(Long id) {
        if (id == null) throw new DaoException("Ошибка: id=null");

        Order managed = em.find(Order.class, id);
        if (managed == null) return false;

        managed.getOrderedBooks().clear();
        em.remove(managed);
        return true;
    }

    public boolean existsByCustomerId(long customerId) {
        if (customerId <= 0) throw new DaoException("Ошибка: customerId некорректен: " + customerId);

        Long cnt = em.createQuery(
                        "select count(o) from Order o where o.customer.id = :cid", Long.class
                ).setParameter("cid", customerId)
                .getSingleResult();

        return cnt != null && cnt > 0;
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

    private features.customers.Customer ensureManagedCustomer(Order entity) {
        long customerId = entity.getCustomer().getId();
        if (customerId == 0) {
            throw new DaoException("Нельзя привязать заказ к клиенту без id (в БД его нет): " + entity.getCustomer());
        }
        return em.getReference(features.customers.Customer.class, customerId);
    }
}
