
package ma.emsi.carbone.service;

import ma.emsi.carbone.dao.RoleDAO;
import ma.emsi.carbone.dao.UtilisateurDAO;
import ma.emsi.carbone.model.Role;
import ma.emsi.carbone.model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDateTime;
import java.util.Optional;

public class AuthentificationService {

    private final UtilisateurDAO utilisateurDAO;
    private final RoleDAO roleDAO;

    public AuthentificationService() {
        this.utilisateurDAO = new UtilisateurDAO();
        this.roleDAO = new RoleDAO();
    }

    public Utilisateur inscrire(
            String nom,
            String email,
            String motDePasse
    ) throws Exception {

        if (nom == null || nom.isBlank()) {
            throw new ValidationException("Name is required.");
        }

        if (email == null || email.isBlank()
                || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new ValidationException("Invalid email address.");
        }

        if (motDePasse == null || motDePasse.length() < 8) {
            throw new ValidationException(
                    "Password must contain at least 8 characters."
            );
        }

        String emailNormalise = email.trim().toLowerCase();

        if (utilisateurDAO.findByEmail(emailNormalise).isPresent()) {
            throw new ValidationException(
                    "This email address is already registered."
            );
        }

        Role roleUser = roleDAO.findAll()
                .stream()
                .filter(role -> "USER".equalsIgnoreCase(role.getNomRole()))
                .findFirst()
                .orElseThrow(() -> new ValidationException(
                        "Default USER role was not found."
                ));

        String motDePasseHash = BCrypt.hashpw(
                motDePasse,
                BCrypt.gensalt(12)
        );

        Utilisateur utilisateur = new Utilisateur(
                0,
                nom.trim(),
                emailNormalise,
                motDePasseHash,
                LocalDateTime.now(),
                roleUser.getIdRole()
        );

        return utilisateurDAO.save(utilisateur);
    }

    public Optional<Utilisateur> connecter(
            String email,
            String motDePasse
    ) throws Exception {

        if (email == null || motDePasse == null) {
            return Optional.empty();
        }

        Optional<Utilisateur> resultat =
                utilisateurDAO.findByEmail(email.trim().toLowerCase());

        if (resultat.isEmpty()) {
            return Optional.empty();
        }

        Utilisateur utilisateur = resultat.get();

        boolean motDePasseCorrect = BCrypt.checkpw(
                motDePasse,
                utilisateur.getMotDePasse()
        );

        return motDePasseCorrect
                ? Optional.of(utilisateur)
                : Optional.empty();
    }
}
