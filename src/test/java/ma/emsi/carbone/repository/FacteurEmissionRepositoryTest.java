
package ma.emsi.carbone.repository;

import jakarta.persistence.EntityManager;
import ma.emsi.carbone.model.Categorie;
import ma.emsi.carbone.model.FacteurEmission;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FacteurEmissionRepositoryTest {

    private final FacteurEmissionRepository facteurRepository =
            new FacteurEmissionRepository();

    private final CategorieRepository categorieRepository =
            new CategorieRepository();

    @Test
    void shouldPerformCompleteCrudOperations() {

        // 1. CREATE A TEMPORARY CATEGORY
        String categoryName = "T" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);

        Categorie categorie = new Categorie();
        categorie.setNomCategorie(categoryName);
        categorie.setDescription("Temporary test category");

        Categorie savedCategory = categorieRepository.save(categorie);

        // 2. CREATE A TEMPORARY EMISSION FACTOR
        String factorName = "TEST_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);

        FacteurEmission facteur = new FacteurEmission();
        facteur.setNomFacteur(factorName);
        facteur.setUnite("kg");
        facteur.setValeur(new BigDecimal("2.500000"));
        facteur.setSource("Integration test");
        facteur.setDateMiseAJour(LocalDate.now());
        facteur.setCategorie(savedCategory);

        FacteurEmission savedFactor = facteurRepository.save(facteur);

        assertNotNull(savedFactor.getIdFacteur());
        Integer factorId = savedFactor.getIdFacteur();

        // 3. READ BY ID
        FacteurEmission found = facteurRepository.findById(factorId);

        assertNotNull(found);
        assertEquals(factorName, found.getNomFacteur());
        assertEquals(0, new BigDecimal("2.500000")
                .compareTo(found.getValeur()));

        // 4. FIND BY NAME
        FacteurEmission foundByName =
                facteurRepository.findByNomFacteur(factorName)
                        .orElseThrow(() -> new AssertionError(
                                "Emission factor was not found by name"
                        ));

        assertEquals(factorId, foundByName.getIdFacteur());

        // 5. FIND BY CATEGORY
        List<FacteurEmission> factors =
                facteurRepository.findByCategorie(savedCategory.getIdCategorie());

        assertTrue(factors.stream().anyMatch(
                f -> f.getIdFacteur().equals(factorId)
        ));

        // 6. CHECK FACTOR-CATEGORY ASSOCIATION
        boolean associationExists = JpaExecutor.execute(em ->
                facteurRepository.existsByIdAndCategorie(
                        em,
                        factorId,
                        savedCategory.getIdCategorie()
                )
        );

        assertTrue(associationExists);

        // 7. UPDATE
        found.setValeur(new BigDecimal("3.750000"));
        facteurRepository.update(found);

        FacteurEmission updated = facteurRepository.findById(factorId);

        assertEquals(0, new BigDecimal("3.750000")
                .compareTo(updated.getValeur()));

        // 8. DELETE FACTOR
        assertTrue(facteurRepository.delete(factorId));
        assertNull(facteurRepository.findById(factorId));

        // 9. DELETE CATEGORY
        assertTrue(categorieRepository.delete(
                savedCategory.getIdCategorie()
        ));
    }
}
