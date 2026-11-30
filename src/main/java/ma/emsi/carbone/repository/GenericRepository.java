
package ma.emsi.carbone.repository;

import jakarta.persistence.EntityManager;

import java.util.List;

public class GenericRepository<T> {

    protected final Class<T> entityClass;

    public GenericRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public T save(T entity) {
        return JpaExecutor.inTransaction(em -> save(em, entity));
    }

    public T save(EntityManager em, T entity) {
        em.persist(entity);
        return entity;
    }

    public T findById(Integer id) {
        return JpaExecutor.execute(em -> findById(em, id));
    }

    public T findById(EntityManager em, Integer id) {
        return em.find(entityClass, id);
    }

    public List<T> findAll() {
        return JpaExecutor.execute(this::findAll);
    }

    public List<T> findAll(EntityManager em) {
        return em.createQuery(
                "SELECT e FROM " + entityClass.getSimpleName() + " e",
                entityClass
        ).getResultList();
    }

    public T update(T entity) {
        return JpaExecutor.inTransaction(em -> update(em, entity));
    }

    public T update(EntityManager em, T entity) {
        return em.merge(entity);
    }

    public boolean delete(Integer id) {
        return JpaExecutor.inTransaction(em -> delete(em, id));
    }

    public boolean delete(EntityManager em, Integer id) {
        T entity = em.find(entityClass, id);

        if (entity == null) {
            return false;
        }

        em.remove(entity);
        return true;
    }
}
