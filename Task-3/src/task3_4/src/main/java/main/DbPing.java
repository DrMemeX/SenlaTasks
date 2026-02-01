package main;

import exceptions.dao.DbConnectionException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class DbPing {

    private static final String SQL = "SELECT COUNT(*) FROM books";

    public static void main(String[] args) {
        EntityManagerFactory emf = null;
        EntityManager em = null;

        try {
            emf = Persistence.createEntityManagerFactory("bookstorePU");
            em = emf.createEntityManager();

            Number count = (Number) em.createNativeQuery(SQL).getSingleResult();
            System.out.println("Количество книг (books): " + count.longValue());
        } catch (Exception e) {
            throw new DbConnectionException("Ошибка подключения/инициализации JPA: " + e.getMessage(), e);
        } finally {
            if (em != null) em.close();
            if (emf != null) emf.close();
        }
    }
}
