package dao.jpa.impl;

import dao.generic.GenericDao;
import exceptions.dao.DaoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

public abstract class AbstractJpaDao<E, ID> implements GenericDao<E, ID> {

    @PersistenceContext
    protected EntityManager em;

    private final Class<E> entityClass;

    protected AbstractJpaDao(Class<E> entityClass) {
        this.entityClass = entityClass;
    }

    @Override
    public E create(E entity) {
        if (entity == null) throw new DaoException("Ошибка: entity=null");
        em.persist(entity);
        return entity;
    }

    @Override
    public Optional<E> findById(ID id) {
        if (id == null) throw new DaoException("Ошибка: id=null");
        return Optional.ofNullable(em.find(entityClass, id));
    }

    @Override
    public List<E> findAll() {
        return findAllInternal(em);
    }

    protected abstract List<E> findAllInternal(EntityManager em);

    @Override
    public E update(E entity) {
        if (entity == null) throw new DaoException("Ошибка: entity=null");
        return em.merge(entity);
    }

    @Override
    public boolean deleteById(ID id) {
        if (id == null) throw new DaoException("Ошибка: id=null");
        E entity = em.find(entityClass, id);
        if (entity == null) return false;
        em.remove(entity);
        return true;
    }
}
