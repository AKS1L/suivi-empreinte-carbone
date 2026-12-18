package ma.emsi.carbone.config;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JpaConnectionTest {

    @Test
    void shouldConnectToDatabaseAndInitializeHibernate() {
        assertNotNull(JpaUtil.getEntityManagerFactory());
        assertTrue(JpaUtil.getEntityManagerFactory().isOpen());

        try (EntityManager entityManager = JpaUtil.getEntityManager()) {
            assertNotNull(entityManager);
            assertTrue(entityManager.isOpen());

            // Execute a simple query to verify the database connection.
            entityManager.createNativeQuery("SELECT 1").getSingleResult();
        }
    }
}