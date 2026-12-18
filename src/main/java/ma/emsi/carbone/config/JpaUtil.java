
package ma.emsi.carbone.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class JpaUtil {

    private static EntityManagerFactory entityManagerFactory;

    private JpaUtil() {
    }

    public static synchronized EntityManagerFactory
    getEntityManagerFactory() {

        if (entityManagerFactory == null ||
                !entityManagerFactory.isOpen()) {

            Properties properties = new Properties();

            try (InputStream input =
                         JpaUtil.class.getResourceAsStream(
                                 "/db.properties")) {

                if (input == null) {
                    throw new IllegalStateException(
                            "db.properties not found."
                    );
                }

                properties.load(input);

            } catch (IOException e) {
                throw new IllegalStateException(
                        "Cannot load database configuration.", e
                );
            }

            Properties jpaProperties = new Properties();

            jpaProperties.put(
                    "jakarta.persistence.jdbc.url",
                    properties.getProperty("db.url")
            );

            jpaProperties.put(
                    "jakarta.persistence.jdbc.user",
                    properties.getProperty("db.username")
            );

            jpaProperties.put(
                    "jakarta.persistence.jdbc.password",
                    properties.getProperty("db.password")
            );

            jpaProperties.put(
                    "jakarta.persistence.jdbc.driver",
                    "com.mysql.cj.jdbc.Driver"
            );

            entityManagerFactory =
                    Persistence.createEntityManagerFactory(
                            "suiviCarbonePU",
                            jpaProperties
                    );
        }

        return entityManagerFactory;
    }

    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static synchronized void close() {
        if (entityManagerFactory != null &&
                entityManagerFactory.isOpen()) {

            entityManagerFactory.close();
            entityManagerFactory = null;
        }
    }
}
