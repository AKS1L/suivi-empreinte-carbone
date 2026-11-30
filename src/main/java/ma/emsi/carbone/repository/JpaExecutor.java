
package ma.emsi.carbone.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import ma.emsi.carbone.config.JpaUtil;

import java.util.function.Function;

public final class JpaExecutor {

    private JpaExecutor() {
    }

    /**
     * Executes a read operation using a new EntityManager.
     */
    public static <T> T execute(Function<EntityManager, T> operation) {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            return operation.apply(em);
        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Executes several operations inside one transaction
     * and one shared persistence context.
     */
    public static <T> T inTransaction(Function<EntityManager, T> operation) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            T result = operation.apply(em);

            transaction.commit();

            return result;

        } catch (RuntimeException exception) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw exception;

        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
    }
}
