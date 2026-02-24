package dao.jpa.impl;

import exceptions.dao.DaoException;
import features.books.Book;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class BookJpaDao extends AbstractJpaDao<Book, Long> {

    public BookJpaDao() {
        super(Book.class);
    }

    @Override
    protected List<Book> findAllInternal(EntityManager em) {
        return em.createQuery("select b from Book b order by b.id", Book.class)
                .getResultList();
    }

    public List<Book> findAllByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        return em.createQuery("SELECT b FROM Book b WHERE b.id IN :ids", Book.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    public Optional<Book> findByTitle(String title) {
        if (title == null) throw new DaoException("Ошибка: title=null");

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
}

