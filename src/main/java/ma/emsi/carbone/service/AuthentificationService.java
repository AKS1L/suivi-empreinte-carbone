
package ma.emsi.carbone.service;

import ma.emsi.carbone.model.Role;
import ma.emsi.carbone.model.Utilisateur;
import ma.emsi.carbone.repository.JpaExecutor;
import ma.emsi.carbone.repository.RoleRepository;
import ma.emsi.carbone.repository.UtilisateurRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public class AuthentificationService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;

    public AuthentificationService() {
        this.utilisateurRepository = new UtilisateurRepository();
        this.roleRepository = new RoleRepository();
    }

    public Utilisateur inscrire(String nom, String email, String motDePasse) {

        if (nom == null || nom.isBlank()) {
            throw new ValidationException("Le nom est obligatoire.");
        }

        if (email == null ||
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new ValidationException("Adresse email invalide.");
        }

        if (motDePasse == null || motDePasse.length() < 8) {
            throw new ValidationException(
                    "Le mot de passe doit contenir au moins 8 caractères."
            );
        }

        String emailNormalise = email.trim().toLowerCase();

        return JpaExecutor.inTransaction(em -> {

            if (utilisateurRepository.findByEmail(em, emailNormalise).isPresent()) {
                throw new ValidationException(
                        "Cette adresse email est déjà utilisée."
                );
            }

            Role role = roleRepository.findByNomRole(em, "USER")
                    .orElseThrow(() -> new ValidationException(
                            "Le rôle USER n'existe pas dans la base de données."
                    ));

            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setNom(nom.trim());
            utilisateur.setEmail(emailNormalise);
            utilisateur.setMotDePasse(BCrypt.hashpw(
                    motDePasse,
                    BCrypt.gensalt(12)
            ));
            utilisateur.setRole(role);

            return utilisateurRepository.save(em, utilisateur);
        });
    }

    public Optional<Utilisateur> connecter(String email, String motDePasse) {

        if (email == null || email.isBlank()
                || motDePasse == null || motDePasse.isBlank()) {
            return Optional.empty();
        }

        String emailNormalise = email.trim().toLowerCase();

        return JpaExecutor.execute(em -> {

            Optional<Utilisateur> utilisateur =
                    utilisateurRepository.findByEmail(em, emailNormalise);

            if (utilisateur.isEmpty()) {
                return Optional.empty();
            }

            Utilisateur compte = utilisateur.get();

            if (!BCrypt.checkpw(motDePasse, compte.getMotDePasse())) {
                return Optional.empty();
            }

            return Optional.of(compte);
        });
    }
}
