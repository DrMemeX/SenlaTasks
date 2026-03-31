package dao.jpa.impl;

import exceptions.dao.DaoException;
import features.customers.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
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

        TypedQuery<Customer> q = em.createQuery(
                "select c from Customer c where lower(c.email) = lower(:email) order by c.id",
                Customer.class
        );
        q.setParameter("email", email);
        q.setMaxResults(1);

        List<Customer> list = q.getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
