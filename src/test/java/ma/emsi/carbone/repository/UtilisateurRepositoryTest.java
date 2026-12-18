
package ma.emsi.carbone.repository;

import ma.emsi.carbone.model.Role;
import ma.emsi.carbone.model.Utilisateur;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UtilisateurRepositoryTest {

    private final UtilisateurRepository utilisateurRepository =
            new UtilisateurRepository();

    private final RoleRepository roleRepository =
            new RoleRepository();

    @Test
    void shouldPerformCompleteCrudOperations() {

        // 1. CREATE A TEMPORARY ROLE
        String roleName = "T" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);

        Role role = new Role();
        role.setNomRole(roleName);
        role.setDescription("Temporary test role");

        Role savedRole = roleRepository.save(role);

        // 2. CREATE A USER
        String email = UUID.randomUUID() + "@test.com";

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom("Test User");
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(
                BCrypt.hashpw("TestPassword123!", BCrypt.gensalt(12))
        );
        utilisateur.setRole(savedRole);

        Utilisateur savedUser =
                utilisateurRepository.save(utilisateur);

        assertNotNull(savedUser.getIdUtilisateur());

        Integer userId = savedUser.getIdUtilisateur();

        // 3. READ
        Utilisateur found =
                utilisateurRepository.findById(userId);

        assertNotNull(found);
        assertEquals(email, found.getEmail());
        assertEquals("Test User", found.getNom());

        // 4. FIND BY EMAIL
        Utilisateur foundByEmail =
                utilisateurRepository.findByEmail(email)
                        .orElseThrow(() -> new AssertionError(
                                "User was not found by email"
                        ));

        assertEquals(userId, foundByEmail.getIdUtilisateur());

        // 5. UPDATE
        found.setNom("Updated Test User");

        utilisateurRepository.update(found);

        Utilisateur updated =
                utilisateurRepository.findById(userId);

        assertEquals("Updated Test User", updated.getNom());

        // 6. DELETE USER
        assertTrue(utilisateurRepository.delete(userId));
        assertNull(utilisateurRepository.findById(userId));

        // 7. DELETE TEMPORARY ROLE
        assertTrue(roleRepository.delete(savedRole.getIdRole()));
    }
}
