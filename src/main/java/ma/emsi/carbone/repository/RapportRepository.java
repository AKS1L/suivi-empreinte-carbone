
package ma.emsi.carbone.repository;

import jakarta.persistence.EntityManager;
import ma.emsi.carbone.model.Rapport;

import java.util.List;

public class RapportRepository extends GenericRepository<Rapport> {

    public RapportRepository() {
        super(Rapport.class);
    }

    public List<Rapport> findByUtilisateur(Integer idUtilisateur) {
        return JpaExecutor.execute(em -> findByUtilisateur(em, idUtilisateur));
    }

    public List<Rapport> findByUtilisateur(
            EntityManager em, Integer idUtilisateur) {

        return em.createQuery(
                        "SELECT r FROM Rapport r " +
                                "WHERE r.utilisateur.idUtilisateur = :id " +
                                "ORDER BY r.dateGeneration DESC",
                        Rapport.class
                ).setParameter("id", idUtilisateur)
                .getResultList();
    }
}
