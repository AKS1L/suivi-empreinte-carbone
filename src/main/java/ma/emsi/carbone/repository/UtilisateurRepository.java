
package ma.emsi.carbone.repository;

import jakarta.persistence.EntityManager;
import ma.emsi.carbone.model.Utilisateur;

import java.util.Optional;

public class UtilisateurRepository extends GenericRepository<Utilisateur> {

    public UtilisateurRepository() {
        super(Utilisateur.class);
    }

    public Optional<Utilisateur> findByEmail(String email) {
        return JpaExecutor.execute(em -> findByEmail(em, email));
    }

    public Optional<Utilisateur> findByEmail(EntityManager em, String email) {
        return em.createQuery(
                        "SELECT u FROM Utilisateur u JOIN FETCH u.role " +
                                "WHERE u.email = :email",
                        Utilisateur.class
                ).setParameter("email", email)
                .getResultStream()
                .findFirst();
    }
}
