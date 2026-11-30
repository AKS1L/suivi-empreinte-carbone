
package ma.emsi.carbone.repository;

import jakarta.persistence.EntityManager;
import ma.emsi.carbone.model.Objectif;

import java.util.List;

public class ObjectifRepository extends GenericRepository<Objectif> {

    public ObjectifRepository() {
        super(Objectif.class);
    }

    public List<Objectif> findByUtilisateur(Integer idUtilisateur) {
        return JpaExecutor.execute(em -> findByUtilisateur(em, idUtilisateur));
    }

    public List<Objectif> findByUtilisateur(
            EntityManager em, Integer idUtilisateur) {

        return em.createQuery(
                        "SELECT o FROM Objectif o " +
                                "WHERE o.utilisateur.idUtilisateur = :id " +
                                "ORDER BY o.dateDebut DESC",
                        Objectif.class
                ).setParameter("id", idUtilisateur)
                .getResultList();
    }
}
