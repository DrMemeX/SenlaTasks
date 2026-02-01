package dao.jpa.impl;

import dao.generic.GenericDao;
import dao.jpa.JpaTransactionManager;
import di.annotation.Inject;
import exceptions.dao.DaoException;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public abstract class AbstractJpaDao<E, ID> implements GenericDao<E, ID> {

    @Inject
    protected JpaTransactionManager tx;

    private final Class<E> entityClass;

    protected AbstractJpaDao(Class<E> entityClass) {
        this.entityClass = entityClass;
    }

    @Override
    public E create(E entity) {
        if (entity == null) throw new DaoException("Ошибка: entity=null");
        try {
            return tx.inTransaction(em -> createInternal(em, entity));
        } catch (DaoException e) {
            throw e;
        } catch (Exception e) {
            throw new DaoException("Ошибка создания: " + safe(entity), e);
        }
    }

    public E create(EntityManager em, E entity) {
        if (em == null) throw new DaoException("Ошибка: entityManager=null");
        if (entity == null) throw new DaoException("Ошибка: entity=null");
        return createInternal(em, entity);
    }

    protected E createInternal(EntityManager em, E entity) {
        em.persist(entity);
        return entity;
    }

    @Override
    public Optional<E> findById(ID id) {
        if (id == null) throw new DaoException("Ошибка: id=null");
        try {
            return tx.inTransaction(em -> findByIdInternal(em, id));
        } catch (DaoException e) {
            throw e;
        } catch (Exception e) {
            throw new DaoException("Ошибка чтения по id=" + id, e);
        }
    }

    public Optional<E> findById(EntityManager em, ID id) {
        if (em == null) throw new DaoException("Ошибка: entityManager=null");
        if (id == null) throw new DaoException("Ошибка: id=null");
        return findByIdInternal(em, id);
    }

    protected Optional<E> findByIdInternal(EntityManager em, ID id) {
        return Optional.ofNullable(em.find(entityClass, id));
    }

    @Override
    public List<E> findAll() {
        try {
            return tx.inTransaction(this::findAllInternal);
        } catch (DaoException e) {
            throw e;
        } catch (Exception e) {
            throw new DaoException("Ошибка чтения списка", e);
        }
    }

    public List<E> findAll(EntityManager em) {
        if (em == null) throw new DaoException("Ошибка: entityManager=null");
        return findAllInternal(em);
    }

    protected abstract List<E> findAllInternal(EntityManager em);

    @Override
    public E update(E entity) {
        if (entity == null) throw new DaoException("Ошибка: entity=null");
        try {
            return tx.inTransaction(em -> updateInternal(em, entity));
        } catch (DaoException e) {
            throw e;
        } catch (Exception e) {
            throw new DaoException("Ошибка обновления: " + safe(entity), e);
        }
    }

    public E update(EntityManager em, E entity) {
        if (em == null) throw new DaoException("Ошибка: entityManager=null");
        if (entity == null) throw new DaoException("Ошибка: entity=null");
        return updateInternal(em, entity);
    }

    protected E updateInternal(EntityManager em, E entity) {
        return em.merge(entity);
    }

    @Override
    public boolean deleteById(ID id) {
        if (id == null) throw new DaoException("Ошибка: id=null");
        try {
            return tx.inTransaction(em -> deleteByIdInternal(em, id));
        } catch (DaoException e) {
            throw e;
        } catch (Exception e) {
            throw new DaoException("Ошибка удаления id=" + id, e);
        }
    }

    public boolean deleteById(EntityManager em, ID id) {
        if (em == null) throw new DaoException("Ошибка: entityManager=null");
        if (id == null) throw new DaoException("Ошибка: id=null");
        return deleteByIdInternal(em, id);
    }

    protected boolean deleteByIdInternal(EntityManager em, ID id) {
        E entity = em.find(entityClass, id);
        if (entity == null) return false;
        em.remove(entity);
        return true;
    }

    protected String safe(Object o) {
        return o == null ? "null" : o.toString();
    }
}
