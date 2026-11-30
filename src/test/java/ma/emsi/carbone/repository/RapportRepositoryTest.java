
package ma.emsi.carbone.repository;

import ma.emsi.carbone.model.Rapport;
import ma.emsi.carbone.model.Role;
import ma.emsi.carbone.model.Utilisateur;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RapportRepositoryTest {

    private final RapportRepository rapportRepository =
            new RapportRepository();

    private final RoleRepository roleRepository =
            new RoleRepository();

    private final UtilisateurRepository utilisateurRepository =
            new UtilisateurRepository();

    @Test
    void shouldPerformCompleteCrudOperations() {

        // 1. CREATE A TEMPORARY ROLE
        String roleName = "T" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);

        Role role = new Role();
        role.setNomRole(roleName);
        role.setDescription("Temporary report test role");

        Role savedRole = roleRepository.save(role);

        // 2. CREATE A TEMPORARY USER
        String email = "test_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10) + "@example.com";

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom("Test Report User");
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(
                BCrypt.hashpw("TestPassword123!", BCrypt.gensalt(12))
        );
        utilisateur.setRole(savedRole);

        Utilisateur savedUser =
                utilisateurRepository.save(utilisateur);

        // 3. CREATE A REPORT
        Rapport rapport = new Rapport();
        rapport.setPeriode("November 2026");
        rapport.setTotalEmissions(new BigDecimal("245.7500"));
        rapport.setUtilisateur(savedUser);

        Rapport savedRapport =
                rapportRepository.save(rapport);

        assertNotNull(savedRapport.getIdRapport());

        Integer rapportId = savedRapport.getIdRapport();
        Integer userId = savedUser.getIdUtilisateur();

        // 4. CHECK AUTOMATIC DATE GENERATION
        assertNotNull(savedRapport.getDateGeneration());

        // 5. FIND BY ID
        Rapport found =
                rapportRepository.findById(rapportId);

        assertNotNull(found);
        assertEquals("November 2026", found.getPeriode());

        assertEquals(
                0,
                new BigDecimal("245.7500")
                        .compareTo(found.getTotalEmissions())
        );

        // 6. FIND REPORTS BY USER
        List<Rapport> userReports =
                rapportRepository.findByUtilisateur(userId);

        assertTrue(userReports.stream().anyMatch(
                r -> r.getIdRapport().equals(rapportId)
        ));

        // 7. UPDATE REPORT
        found.setPeriode("November 2026 - Updated");
        found.setTotalEmissions(new BigDecimal("200.5000"));

        rapportRepository.update(found);

        Rapport updated =
                rapportRepository.findById(rapportId);

        assertEquals(
                "November 2026 - Updated",
                updated.getPeriode()
        );

        assertEquals(
                0,
                new BigDecimal("200.5000")
                        .compareTo(updated.getTotalEmissions())
        );

        // 8. DELETE REPORT
        assertTrue(rapportRepository.delete(rapportId));

        assertNull(rapportRepository.findById(rapportId));

        // 9. DELETE TEMPORARY USER AND ROLE
        assertTrue(utilisateurRepository.delete(userId));

        assertTrue(roleRepository.delete(savedRole.getIdRole()));
    }
}
