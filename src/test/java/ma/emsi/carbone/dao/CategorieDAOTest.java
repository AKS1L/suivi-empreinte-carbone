
package ma.emsi.carbone.dao;

import ma.emsi.carbone.model.Categorie;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CategorieDAOTest {

    private final CategorieDAO categorieDAO = new CategorieDAO();

    @Test
    void shouldPerformCompleteCrudOperations() throws Exception {

        // 1. Create a unique category
        String uniqueName = "TEST_" + UUID.randomUUID();

        Categorie categorie = new Categorie(
                0,
                uniqueName,
                "Temporary category for DAO testing"
        );

        Categorie saved = categorieDAO.save(categorie);

        assertNotNull(saved);
        assertTrue(saved.getIdCategorie() > 0);

        int id = saved.getIdCategorie();

        try {
            // 2. Find category by ID
            Optional<Categorie> found = categorieDAO.findById(id);

            assertTrue(found.isPresent());
            assertEquals(uniqueName, found.get().getNomCategorie());

            // 3. Find all categories
            assertTrue(
                    categorieDAO.findAll()
                            .stream()
                            .anyMatch(c -> c.getIdCategorie() == id)
            );

            // 4. Update category
            saved.setDescription("Updated test description");

            assertTrue(categorieDAO.update(saved));

            Optional<Categorie> updated = categorieDAO.findById(id);

            assertTrue(updated.isPresent());
            assertEquals(
                    "Updated test description",
                    updated.get().getDescription()
            );

        } finally {
            // 5. Delete test category, even if an assertion fails
            categorieDAO.delete(id);
        }

        // 6. Verify deletion
        assertTrue(categorieDAO.findById(id).isEmpty());
    }
}
