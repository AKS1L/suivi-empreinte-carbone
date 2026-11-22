
package ma.emsi.carbone.service;

import ma.emsi.carbone.dao.*;
import ma.emsi.carbone.model.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RapportServiceTest {

    private final RapportService rapportService =
            new RapportService();

    private final RapportDAO rapportDAO = new RapportDAO();
    private final ActiviteDAO activiteDAO = new ActiviteDAO();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final RoleDAO roleDAO = new RoleDAO();
    private final FacteurEmissionDAO facteurDAO =
            new FacteurEmissionDAO();

    @Test
    void shouldGenerateReportWithCorrectTotal() throws Exception {

        int userId = 0;
        int activityId = 0;
        int reportId = 0;

        try {
            // 1. Find USER role
            Role userRole = roleDAO.findAll()
                    .stream()
                    .filter(r -> "USER".equalsIgnoreCase(r.getNomRole()))
                    .findFirst()
                    .orElseThrow(() ->
                            new AssertionError("USER role not found"));

            // 2. Find an emission factor
            FacteurEmission facteur = facteurDAO.findAll()
                    .stream()
                    .findFirst()
                    .orElseThrow(() ->
                            new AssertionError("No emission factor found"));

            // 3. Create temporary user
            String email = "report_" +
                    UUID.randomUUID() + "@example.com";

            String hashedPassword =
                    org.mindrot.jbcrypt.BCrypt.hashpw(
                            "TestPassword123",
                            org.mindrot.jbcrypt.BCrypt.gensalt(12)
                    );

            Utilisateur user = new Utilisateur(
                    0,
                    "Report Test User",
                    email,
                    hashedPassword,
                    LocalDateTime.now(),
                    userRole.getIdRole()
            );

            userId = utilisateurDAO.save(user).getIdUtilisateur();

            // 4. Create an activity
            LocalDate today = LocalDate.now();

            BigDecimal quantity = new BigDecimal("10.000");

            BigDecimal emissions = quantity
                    .multiply(facteur.getValeur())
                    .setScale(4, java.math.RoundingMode.HALF_UP);

            Activite activity = new Activite(
                    0,
                    "Activity for report test",
                    quantity,
                    facteur.getUnite(),
                    today,
                    emissions,
                    facteur.getValeur(),
                    userId,
                    facteur.getIdCategorie(),
                    facteur.getIdFacteur()
            );

            activityId =
                    activiteDAO.save(activity).getIdActivite();

            // 5. Generate report
            Rapport rapport = rapportService.genererRapport(
                    userId,
                    today,
                    today
            );

            reportId = rapport.getIdRapport();

            assertTrue(reportId > 0);

            // 6. Verify total emissions
            assertEquals(
                    0,
                    emissions.compareTo(rapport.getTotalEmissions())
            );

            // 7. Verify report is stored in database
            Optional<Rapport> savedReport =
                    rapportDAO.findById(reportId);

            assertTrue(savedReport.isPresent());

            assertEquals(
                    0,
                    emissions.compareTo(
                            savedReport.get().getTotalEmissions()
                    )
            );

            // 8. Verify report period
            assertEquals(
                    today + " au " + today,
                    rapport.getPeriode()
            );

        } finally {
            // Clean up temporary records
            if (reportId > 0) {
                rapportDAO.delete(reportId);
            }

            if (activityId > 0) {
                activiteDAO.delete(activityId);
            }

            if (userId > 0) {
                utilisateurDAO.delete(userId);
            }
        }
    }

    @Test
    void shouldRejectInvalidReportPeriod() {

        assertThrows(
                ValidationException.class,
                () -> rapportService.genererRapport(
                        1,
                        LocalDate.now(),
                        LocalDate.now().minusDays(1)
                )
        );
    }

    @Test
    void shouldRejectInvalidUserId() {

        assertThrows(
                ValidationException.class,
                () -> rapportService.genererRapport(
                        0,
                        LocalDate.now(),
                        LocalDate.now()
                )
        );
    }
}
