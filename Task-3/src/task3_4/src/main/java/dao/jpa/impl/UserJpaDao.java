package dao.jpa.impl;

import exceptions.dao.DaoException;
import features.users.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserJpaDao extends AbstractJpaDao<User, Long> {

    public UserJpaDao() {
        super(User.class);
    }

    @Override
    protected List<User> findAllInternal(EntityManager em) {
        return em.createQuery("select u from User u order by u.id", User.class)
                .getResultList();
    }

    public Optional<User> findByUsername(String username) {
        if (username == null) throw new DaoException("Ошибка: username=null");

        TypedQuery<User> q = em.createQuery(
                "select u from User u where lower(u.username) = lower(:username) order by u.id",
                User.class
        );
        q.setParameter("username", username);
        q.setMaxResults(1);

        List<User> list = q.getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}