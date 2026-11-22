
package ma.emsi.carbone.dao;

import ma.emsi.carbone.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.*;

class ActiviteDAOTest {

    private final ActiviteDAO activiteDAO = new ActiviteDAO();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final RoleDAO roleDAO = new RoleDAO();
    private final FacteurEmissionDAO facteurDAO = new FacteurEmissionDAO();

    @Test
    void shouldPerformActivityOperations() throws Exception {

        int userId = 0;
        int activityId = 0;

        try {
            // 1. Find USER role
            Role userRole = roleDAO.findAll()
                    .stream()
                    .filter(r -> "USER".equalsIgnoreCase(r.getNomRole()))
                    .findFirst()
                    .orElseThrow(() ->
                            new AssertionError("USER role not found."));

            // 2. Find an emission factor
            FacteurEmission facteur = facteurDAO.findAll()
                    .stream()
                    .findFirst()
                    .orElseThrow(() ->
                            new AssertionError("No emission factor found."));

            // 3. Create temporary user
            String email = "test_" + UUID.randomUUID() + "@example.com";

            String hashedPassword = BCrypt.hashpw(
                    "TestPassword123",
                    BCrypt.gensalt(12)
            );

            Utilisateur utilisateur = new Utilisateur(
                    0,
                    "Test User",
                    email,
                    hashedPassword,
                    LocalDateTime.now(),
                    userRole.getIdRole()
            );

            Utilisateur savedUser = utilisateurDAO.save(utilisateur);
            userId = savedUser.getIdUtilisateur();

            assertTrue(userId > 0);

            // 4. Calculate test emissions
            BigDecimal quantite = new BigDecimal("10.000");

            BigDecimal emissions = quantite
                    .multiply(facteur.getValeur())
                    .setScale(4, RoundingMode.HALF_UP);

            // 5. Create activity
            Activite activite = new Activite(
                    0,
                    "Temporary DAO test activity",
                    quantite,
                    facteur.getUnite(),
                    LocalDate.now(),
                    emissions,
                    facteur.getValeur(),
                    userId,
                    facteur.getIdCategorie(),
                    facteur.getIdFacteur()
            );

            Activite savedActivity = activiteDAO.save(activite);
            activityId = savedActivity.getIdActivite();

            assertTrue(activityId > 0);

            // 6. Find activity by ID
            Optional<Activite> found =
                    activiteDAO.findById(activityId);

            assertTrue(found.isPresent());
            assertEquals(
                    "Temporary DAO test activity",
                    found.get().getDescription()
            );

            // 7. Find activities by user and period
            int savedActivityId = activityId;

            assertTrue(
                    activiteDAO.findByUtilisateurEtPeriode(
                            userId,
                            LocalDate.now().minusDays(1),
                            LocalDate.now().plusDays(1)
                    ).stream().anyMatch(
                            a -> a.getIdActivite() == savedActivityId
                    )
            );

            // 8. Update activity
            savedActivity.setDescription("Updated test activity");

            assertTrue(activiteDAO.update(savedActivity));

            Optional<Activite> updated =
                    activiteDAO.findById(activityId);

            assertTrue(updated.isPresent());
            assertEquals(
                    "Updated test activity",
                    updated.get().getDescription()
            );

        } finally {
            // Clean up temporary records
            if (activityId > 0) {
                activiteDAO.delete(activityId);
            }

            if (userId > 0) {
                utilisateurDAO.delete(userId);
            }
        }

        // 9. Verify activity deletion
        assertTrue(activiteDAO.findById(activityId).isEmpty());
    }
}
