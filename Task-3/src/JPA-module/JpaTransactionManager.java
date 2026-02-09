package dao.jpa;

import di.annotation.Component;
import di.annotation.Singleton;
import exceptions.dao.DaoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.function.Consumer;
import java.util.function.Function;

@Component
@Singleton
public class JpaTransactionManager {

    public <T> T inTransaction(Function<EntityManager, T> action) {
        if (action == null) throw new DaoException("Ошибка: action=null");

        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            T res = action.apply(em);
            tx.commit();
            return res;
        } catch (Exception e) {
            rollbackQuietly(tx);
            throw (e instanceof DaoException) ? (DaoException) e : new DaoException("Ошибка транзакции", e);
        } finally {
            closeQuietly(em);
        }
    }

    public void inTransactionVoid(Consumer<EntityManager> action) {
        if (action == null) throw new DaoException("Ошибка: action=null");
        inTransaction(em -> {
            action.accept(em);
            return null;
        });
    }

    private void rollbackQuietly(EntityTransaction tx) {
        try {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
        } catch (Exception ignored) {
        }
    }

    private void closeQuietly(EntityManager em) {
        try {
            if (em != null && em.isOpen()) {
                em.close();
            }
        } catch (Exception ignored) {
        }
    }
}
