package dao.jpa.impl;

import di.annotation.Component;
import di.annotation.Singleton;
import exceptions.dao.DaoException;
import features.customers.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

@Component
@Singleton
public class CustomerJpaDao extends AbstractJpaDao<Customer, Long> {

    public CustomerJpaDao() {
        super(Customer.class);
    }

    @Override
    protected List<Customer> findAllInternal(EntityManager em) {
        return em.createQuery("select c from Customer c order by c.id", Customer.class)
                .getResultList();
    }

    public Optional<Customer> findByEmail(String email) {
        if (email == null) throw new DaoException("Ошибка: email=null");

        try {
            return tx.inTransaction(em -> findByEmailInternal(em, email));
        } catch (DaoException e) {
            throw e;
        } catch (Exception e) {
            throw new DaoException("Ошибка чтения клиента по email=" + email, e);
        }
    }

    public Optional<Customer> findByEmail(EntityManager em, String email) {
        if (em == null) throw new DaoException("Ошибка: entityManager=null");
        if (email == null) throw new DaoException("Ошибка: email=null");
        return findByEmailInternal(em, email);
    }

    private Optional<Customer> findByEmailInternal(EntityManager em, String email) {
        TypedQuery<Customer> q = em.createQuery(
                "select c from Customer c where lower(c.email) = lower(:email) order by c.id",
                Customer.class
        );
        q.setParameter("email", email);
        q.setMaxResults(1);
        List<Customer> list = q.getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    protected Customer updateInternal(EntityManager em, Customer entity) {
        if (entity == null) throw new DaoException("Ошибка: customer=null");
        if (entity.isNew()) throw new DaoException("Ошибка: нельзя обновить клиента без id");
        return em.merge(entity);
    }
}
