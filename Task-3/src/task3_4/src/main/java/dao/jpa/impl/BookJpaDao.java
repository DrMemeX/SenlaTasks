package dao.jpa.impl;

import di.annotation.Component;
import di.annotation.Singleton;
import exceptions.dao.DaoException;
import features.books.Book;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

@Component
@Singleton
public class BookJpaDao extends AbstractJpaDao<Book, Long> {

    public BookJpaDao() {
        super(Book.class);
    }

    @Override
    protected List<Book> findAllInternal(EntityManager em) {
        return em.createQuery("select b from Book b order by b.id", Book.class)
                .getResultList();
    }

    public Optional<Book> findByTitle(String title) {
        if (title == null) throw new DaoException("Ошибка: title=null");
        try {
            return tx.inTransaction(em -> findByTitleInternal(em, title));
        } catch (DaoException e) {
            throw e;
        } catch (Exception e) {
            throw new DaoException("Ошибка чтения книги по title=" + title, e);
        }
    }

    public Optional<Book> findByTitle(EntityManager em, String title) {
        if (em == null) throw new DaoException("Ошибка: entityManager=null");
        if (title == null) throw new DaoException("Ошибка: title=null");
        return findByTitleInternal(em, title);
    }

    private Optional<Book> findByTitleInternal(EntityManager em, String title) {
        TypedQuery<Book> q = em.createQuery(
                "select b from Book b where lower(b.title) = lower(:title) order by b.id",
                Book.class
        );
        q.setParameter("title", title);
        q.setMaxResults(1);
        List<Book> list = q.getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Optional<Book> findByTitleAndAuthor(String title, String author) {
        if (title == null) throw new DaoException("Ошибка: title=null");
        if (author == null) throw new DaoException("Ошибка: author=null");

        try {
            return tx.inTransaction(em -> findByTitleAndAuthorInternal(em, title, author));
        } catch (DaoException e) {
            throw e;
        } catch (Exception e) {
            throw new DaoException("Ошибка чтения книги по title+author=" + title + "/" + author, e);
        }
    }

    public Optional<Book> findByTitleAndAuthor(EntityManager em, String title, String author) {
        if (em == null) throw new DaoException("Ошибка: entityManager=null");
        if (title == null) throw new DaoException("Ошибка: title=null");
        if (author == null) throw new DaoException("Ошибка: author=null");
        return findByTitleAndAuthorInternal(em, title, author);
    }

    private Optional<Book> findByTitleAndAuthorInternal(EntityManager em, String title, String author) {
        TypedQuery<Book> q = em.createQuery(
                "select b from Book b " +
                        "where lower(b.title) = lower(:title) and lower(b.author) = lower(:author) " +
                        "order by b.id",
                Book.class
        );
        q.setParameter("title", title);
        q.setParameter("author", author);
        q.setMaxResults(1);
        List<Book> list = q.getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    protected Book updateInternal(EntityManager em, Book entity) {
        if (entity == null) throw new DaoException("Ошибка: book=null");
        if (entity.isNew()) throw new DaoException("Ошибка: нельзя обновить книгу без id");
        return em.merge(entity);
    }
}
