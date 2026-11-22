
package ma.emsi.carbone.database;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DatabaseMetaData;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @Test
    void shouldConnectToDatabase() throws Exception {

        try (Connection connection = DatabaseConnection.getConnection()) {

            assertNotNull(connection);
            assertFalse(connection.isClosed());

            DatabaseMetaData metadata = connection.getMetaData();

            assertEquals("MySQL", metadata.getDatabaseProductName());
            assertEquals("suivi_carbone", connection.getCatalog());

            System.out.println("Database connection successful!");
            System.out.println("Database: " + connection.getCatalog());
            System.out.println("Server: " + metadata.getDatabaseProductName());
        }
    }
}
