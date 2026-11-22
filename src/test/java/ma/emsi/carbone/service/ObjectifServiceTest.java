
package ma.emsi.carbone.service;

import ma.emsi.carbone.dao.ObjectifDAO;
import ma.emsi.carbone.dao.RoleDAO;
import ma.emsi.carbone.dao.UtilisateurDAO;
import ma.emsi.carbone.model.Objectif;
import ma.emsi.carbone.model.Role;
import ma.emsi.carbone.model.Utilisateur;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ObjectifServiceTest {

    private final ObjectifService objectifService =
            new ObjectifService();

    private final ObjectifDAO objectifDAO =
            new ObjectifDAO();

    private final UtilisateurDAO utilisateurDAO =
            new UtilisateurDAO();

    private final RoleDAO roleDAO =
            new RoleDAO();

    @Test
    void shouldCreateUpdateAndDeleteObjective() throws Exception {

        int userId = 0;
        int objectifId = 0;

        try {
            // 1. Find USER role
            Role userRole = roleDAO.findAll()
                    .stream()
                    .filter(r -> "USER".equalsIgnoreCase(r.getNomRole()))
                    .findFirst()
                    .orElseThrow(() ->
                            new AssertionError("USER role not found"));

            // 2. Create temporary user
            String email = "objective_" +
                    UUID.randomUUID() + "@example.com";

            Utilisateur user = new Utilisateur(
                    0,
                    "Objective Test",
                    email,
                    org.mindrot.jbcrypt.BCrypt.hashpw(
                            "TestPassword123",
                            org.mindrot.jbcrypt.BCrypt.gensalt(12)
                    ),
                    LocalDateTime.now(),
                    userRole.getIdRole()
            );

            userId = utilisateurDAO.save(user).getIdUtilisateur();

            // 3. Create objective
            Objectif objectif = new Objectif(
                    0,
                    "Reduce carbon emissions",
                    new BigDecimal("100.0000"),
                    LocalDate.now(),
                    LocalDate.now().plusMonths(1),
                    null,
                    userId
            );

            Objectif saved = objectifService.ajouterObjectif(objectif);
            objectifId = saved.getIdObjectif();

            assertTrue(objectifId > 0);
            assertNotNull(saved.getStatut());

            // 4. Update objective
            saved.setTitre("Updated carbon objective");

            assertTrue(objectifService.modifierObjectif(saved));

            Optional<Objectif> updated =
                    objectifDAO.findById(objectifId);

            assertTrue(updated.isPresent());
            assertEquals(
                    "Updated carbon objective",
                    updated.get().getTitre()
            );

            // 5. Reject zero target
            Objectif invalidTarget = new Objectif(
                    0,
                    "Invalid target",
                    BigDecimal.ZERO,
                    LocalDate.now(),
                    LocalDate.now().plusMonths(1),
                    null,
                    userId
            );

            assertThrows(
                    ValidationException.class,
                    () -> objectifService.ajouterObjectif(invalidTarget)
            );

            // 6. Reject invalid date range
            Objectif invalidDates = new Objectif(
                    0,
                    "Invalid dates",
                    new BigDecimal("100"),
                    LocalDate.now(),
                    LocalDate.now().minusDays(1),
                    null,
                    userId
            );

            assertThrows(
                    ValidationException.class,
                    () -> objectifService.ajouterObjectif(invalidDates)
            );

        } finally {
            if (objectifId > 0) {
                objectifDAO.delete(objectifId);
            }

            if (userId > 0) {
                utilisateurDAO.delete(userId);
            }
        }

        assertTrue(objectifDAO.findById(objectifId).isEmpty());
    }
}
