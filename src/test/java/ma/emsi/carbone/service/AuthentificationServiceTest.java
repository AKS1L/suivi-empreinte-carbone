
package ma.emsi.carbone.service;

import ma.emsi.carbone.dao.UtilisateurDAO;
import ma.emsi.carbone.model.Utilisateur;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AuthentificationServiceTest {

    private final AuthentificationService authService =
            new AuthentificationService();

    private final UtilisateurDAO utilisateurDAO =
            new UtilisateurDAO();

    @Test
    void shouldRegisterAndAuthenticateUser() throws Exception {

        String email = "test_" + UUID.randomUUID() + "@example.com";
        String password = "TestPassword123";

        try {
            // 1. Register a new user
            Utilisateur registered =
                    authService.inscrire("Test User", email, password);

            assertNotNull(registered);
            assertTrue(registered.getIdUtilisateur() > 0);

            // 2. Verify that the password is hashed
            assertNotEquals(password, registered.getMotDePasse());
            assertTrue(registered.getMotDePasse().startsWith("$2"));

            // 3. Login with correct credentials
            Optional<Utilisateur> login =
                    authService.connecter(email, password);

            assertTrue(login.isPresent());
            assertEquals(email, login.get().getEmail());

            // 4. Login with incorrect password
            Optional<Utilisateur> wrongLogin =
                    authService.connecter(email, "WrongPassword123");

            assertTrue(wrongLogin.isEmpty());

            // 5. Reject duplicate email
            assertThrows(
                    ValidationException.class,
                    () -> authService.inscrire(
                            "Another User",
                            email,
                            "AnotherPassword123"
                    )
            );

        } finally {
            // 6. Clean up temporary test user
            Optional<Utilisateur> temporaryUser =
                    utilisateurDAO.findByEmail(email);

            if (temporaryUser.isPresent()) {
                utilisateurDAO.delete(
                        temporaryUser.get().getIdUtilisateur()
                );
            }
        }
    }
}
