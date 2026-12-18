
package ma.emsi.carbone.repository;

import ma.emsi.carbone.model.*;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ActiviteRepositoryTest {

    private final ActiviteRepository activiteRepository =
            new ActiviteRepository();

    private final RoleRepository roleRepository =
            new RoleRepository();

    private final UtilisateurRepository utilisateurRepository =
            new UtilisateurRepository();

    private final CategorieRepository categorieRepository =
            new CategorieRepository();

    private final FacteurEmissionRepository facteurRepository =
            new FacteurEmissionRepository();

    @Test
    void shouldPerformCompleteCrudAndEmissionQueries() {

        // 1. CREATE A TEMPORARY ROLE
        String roleName = "T" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);

        Role role = new Role();
        role.setNomRole(roleName);
        role.setDescription("Temporary integration test role");

        Role savedRole = roleRepository.save(role);

        // 2. CREATE A TEMPORARY USER
        String email = "test_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10) + "@example.com";

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom("Test Activity User");
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(
                BCrypt.hashpw("TestPassword123!", BCrypt.gensalt(12))
        );
        utilisateur.setRole(savedRole);

        Utilisateur savedUser =
                utilisateurRepository.save(utilisateur);

        // 3. CREATE A TEMPORARY CATEGORY
        String categoryName = "T" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);

        Categorie categorie = new Categorie();
        categorie.setNomCategorie(categoryName);
        categorie.setDescription("Temporary activity test category");

        Categorie savedCategory =
                categorieRepository.save(categorie);

        // 4. CREATE A TEMPORARY EMISSION FACTOR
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

        FacteurEmission savedFactor =
                facteurRepository.save(facteur);

        // 5. CREATE AN ACTIVITY
        LocalDate activityDate = LocalDate.now().minusDays(5);

        Activite activite = new Activite();
        activite.setDescription("Temporary test activity");
        activite.setQuantite(new BigDecimal("5.000"));
        activite.setUnite("kg");
        activite.setDateActivite(activityDate);
        activite.setFacteurUtilise(new BigDecimal("2.500000"));
        activite.setEmissionsCo2e(new BigDecimal("12.5000"));
        activite.setUtilisateur(savedUser);
        activite.setCategorie(savedCategory);
        activite.setFacteurEmission(savedFactor);

        Activite savedActivity =
                activiteRepository.save(activite);

        assertNotNull(savedActivity.getIdActivite());

        Integer activityId = savedActivity.getIdActivite();
        Integer userId = savedUser.getIdUtilisateur();

        // 6. FIND BY ID
        Activite found = activiteRepository.findById(activityId);

        assertNotNull(found);
        assertEquals("Temporary test activity", found.getDescription());

        // 7. FIND ACTIVITIES BY USER
        List<Activite> userActivities =
                activiteRepository.findByUtilisateur(userId);

        assertTrue(userActivities.stream().anyMatch(
                a -> a.getIdActivite().equals(activityId)
        ));

        // 8. FIND ACTIVITIES BY USER AND PERIOD
        LocalDate startDate = activityDate.minusDays(1);
        LocalDate endDate = activityDate.plusDays(1);

        List<Activite> periodActivities =
                activiteRepository.findByUtilisateurEtPeriode(
                        userId,
                        startDate,
                        endDate
                );

        assertTrue(periodActivities.stream().anyMatch(
                a -> a.getIdActivite().equals(activityId)
        ));

        // 9. CALCULATE TOTAL EMISSIONS
        BigDecimal totalEmissions =
                activiteRepository.sumEmissionsByUtilisateurEtPeriode(
                        userId,
                        startDate,
                        endDate
                );

        assertEquals(
                0,
                new BigDecimal("12.5000").compareTo(totalEmissions)
        );

        // 10. UPDATE ACTIVITY
        found.setDescription("Updated test activity");
        found.setQuantite(new BigDecimal("6.000"));
        found.setEmissionsCo2e(new BigDecimal("15.0000"));

        activiteRepository.update(found);

        Activite updated =
                activiteRepository.findById(activityId);

        assertEquals("Updated test activity", updated.getDescription());

        assertEquals(
                0,
                new BigDecimal("15.0000")
                        .compareTo(updated.getEmissionsCo2e())
        );

        // 11. DELETE ACTIVITY
        assertTrue(activiteRepository.delete(activityId));
        assertNull(activiteRepository.findById(activityId));

        // 12. DELETE TEMPORARY DEPENDENCIES
        assertTrue(facteurRepository.delete(
                savedFactor.getIdFacteur()
        ));

        assertTrue(categorieRepository.delete(
                savedCategory.getIdCategorie()
        ));

        assertTrue(utilisateurRepository.delete(
                savedUser.getIdUtilisateur()
        ));

        assertTrue(roleRepository.delete(
                savedRole.getIdRole()
        ));
    }
}
