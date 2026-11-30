
package ma.emsi.carbone.repository;

import ma.emsi.carbone.model.Categorie;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CategorieRepositoryTest {

    private final CategorieRepository categorieRepository =
            new CategorieRepository();

    @Test
    void shouldPerformCompleteCrudOperations() {

        // 1. CREATE
        String uniqueName = "TEST_" + UUID.randomUUID();

        Categorie categorie = new Categorie();
        categorie.setNomCategorie(uniqueName);
        categorie.setDescription("Integration test category");

        Categorie saved = categorieRepository.save(categorie);

        assertNotNull(saved.getIdCategorie());
        assertEquals(uniqueName, saved.getNomCategorie());

        Integer id = saved.getIdCategorie();

        // 2. READ
        Categorie found = categorieRepository.findById(id);

        assertNotNull(found);
        assertEquals(uniqueName, found.getNomCategorie());
        assertEquals("Integration test category", found.getDescription());

        // 3. UPDATE
        found.setDescription("Updated integration test category");

        Categorie updated = categorieRepository.update(found);

        assertNotNull(updated);
        assertEquals(
                "Updated integration test category",
                updated.getDescription()
        );

        Categorie updatedFromDatabase =
                categorieRepository.findById(id);

        assertEquals(
                "Updated integration test category",
                updatedFromDatabase.getDescription()
        );

        // 4. DELETE
        boolean deleted = categorieRepository.delete(id);

        assertTrue(deleted);
        assertNull(categorieRepository.findById(id));
    }
}
