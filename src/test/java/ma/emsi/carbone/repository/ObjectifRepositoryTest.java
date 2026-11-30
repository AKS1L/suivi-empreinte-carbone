
package ma.emsi.carbone.repository;

import ma.emsi.carbone.model.Objectif;
import ma.emsi.carbone.model.Role;
import ma.emsi.carbone.model.StatutObjectif;
import ma.emsi.carbone.model.Utilisateur;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ObjectifRepositoryTest {

    private final ObjectifRepository objectifRepository =
            new ObjectifRepository();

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
        role.setDescription("Temporary objective test role");

        Role savedRole = roleRepository.save(role);

        // 2. CREATE A TEMPORARY USER
        String email = "test_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10) + "@example.com";

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom("Test Objective User");
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(
                BCrypt.hashpw("TestPassword123!", BCrypt.gensalt(12))
        );
        utilisateur.setRole(savedRole);

        Utilisateur savedUser =
                utilisateurRepository.save(utilisateur);

        // 3. CREATE AN OBJECTIVE
        Objectif objectif = new Objectif();
        objectif.setTitre("Reduce carbon emissions");
        objectif.setValeurCible(new BigDecimal("100.0000"));
        objectif.setDateDebut(LocalDate.now());
        objectif.setDateFin(LocalDate.now().plusMonths(3));
        objectif.setStatut(StatutObjectif.EN_COURS);
        objectif.setUtilisateur(savedUser);

        Objectif savedObjectif =
                objectifRepository.save(objectif);

        assertNotNull(savedObjectif.getIdObjectif());

        Integer objectifId = savedObjectif.getIdObjectif();
        Integer userId = savedUser.getIdUtilisateur();

        // 4. FIND BY ID
        Objectif found =
                objectifRepository.findById(objectifId);

        assertNotNull(found);
        assertEquals("Reduce carbon emissions", found.getTitre());

        assertEquals(
                0,
                new BigDecimal("100.0000")
                        .compareTo(found.getValeurCible())
        );

        assertEquals(StatutObjectif.EN_COURS, found.getStatut());

        // 5. FIND OBJECTIVES BY USER
        List<Objectif> userObjectives =
                objectifRepository.findByUtilisateur(userId);

        assertTrue(userObjectives.stream().anyMatch(
                o -> o.getIdObjectif().equals(objectifId)
        ));

        // 6. UPDATE OBJECTIVE
        found.setTitre("Updated carbon reduction objective");
        found.setValeurCible(new BigDecimal("80.0000"));
        found.setStatut(StatutObjectif.ATTEINT);

        objectifRepository.update(found);

        Objectif updated =
                objectifRepository.findById(objectifId);

        assertEquals(
                "Updated carbon reduction objective",
                updated.getTitre()
        );

        assertEquals(
                0,
                new BigDecimal("80.0000")
                        .compareTo(updated.getValeurCible())
        );

        assertEquals(StatutObjectif.ATTEINT, updated.getStatut());

        // 7. DELETE OBJECTIVE
        assertTrue(objectifRepository.delete(objectifId));

        assertNull(objectifRepository.findById(objectifId));

        // 8. DELETE TEMPORARY USER AND ROLE
        assertTrue(utilisateurRepository.delete(userId));

        assertTrue(roleRepository.delete(savedRole.getIdRole()));
    }
}
