
package ma.emsi.carbone.repository;

import jakarta.persistence.EntityManager;
import ma.emsi.carbone.model.Activite;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ActiviteRepository extends GenericRepository<Activite> {

    public ActiviteRepository() {
        super(Activite.class);
    }

    public List<Activite> findByUtilisateur(Integer idUtilisateur) {
        return JpaExecutor.execute(em -> findByUtilisateur(em, idUtilisateur));
    }

    public List<Activite> findByUtilisateur(
            EntityManager em, Integer idUtilisateur) {

        return em.createQuery(
                        "SELECT a FROM Activite a " +
                                "WHERE a.utilisateur.idUtilisateur = :id " +
                                "ORDER BY a.dateActivite DESC",
                        Activite.class
                ).setParameter("id", idUtilisateur)
                .getResultList();
    }

    public List<Activite> findByUtilisateurEtPeriode(
            Integer idUtilisateur, LocalDate debut, LocalDate fin) {

        return JpaExecutor.execute(
                em -> findByUtilisateurEtPeriode(em, idUtilisateur, debut, fin)
        );
    }

    public List<Activite> findByUtilisateurEtPeriode(
            EntityManager em,
            Integer idUtilisateur,
            LocalDate debut,
            LocalDate fin) {

        return em.createQuery(
                        "SELECT a FROM Activite a " +
                                "WHERE a.utilisateur.idUtilisateur = :id " +
                                "AND a.dateActivite BETWEEN :debut AND :fin " +
                                "ORDER BY a.dateActivite",
                        Activite.class
                ).setParameter("id", idUtilisateur)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getResultList();
    }

    public BigDecimal sumEmissionsByUtilisateurEtPeriode(
            Integer idUtilisateur, LocalDate debut, LocalDate fin) {

        return JpaExecutor.execute(
                em -> sumEmissionsByUtilisateurEtPeriode(
                        em, idUtilisateur, debut, fin
                )
        );
    }

    public BigDecimal sumEmissionsByUtilisateurEtPeriode(
            EntityManager em,
            Integer idUtilisateur,
            LocalDate debut,
            LocalDate fin) {

        return em.createQuery(
                        "SELECT COALESCE(SUM(a.emissionsCo2e), :zero) " +
                                "FROM Activite a " +
                                "WHERE a.utilisateur.idUtilisateur = :id " +
                                "AND a.dateActivite BETWEEN :debut AND :fin",
                        BigDecimal.class
                ).setParameter("zero", BigDecimal.ZERO)
                .setParameter("id", idUtilisateur)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getSingleResult();
    }

    public List<Activite> findByUtilisateurAvecDetails(Integer idUtilisateur) {
        return JpaExecutor.execute(em -> em.createQuery(
                        "SELECT a FROM Activite a " +
                                "JOIN FETCH a.categorie " +
                                "JOIN FETCH a.facteurEmission " +
                                "WHERE a.utilisateur.idUtilisateur = :id " +
                                "ORDER BY a.dateActivite DESC",
                        Activite.class
                ).setParameter("id", idUtilisateur)
                .getResultList());
    }

    public List<Activite> findByUtilisateurEtPeriodeAvecDetails(
            Integer idUtilisateur, LocalDate debut, LocalDate fin) {

        return JpaExecutor.execute(em -> em.createQuery(
                        "SELECT a FROM Activite a " +
                                "JOIN FETCH a.categorie " +
                                "JOIN FETCH a.facteurEmission " +
                                "WHERE a.utilisateur.idUtilisateur = :id " +
                                "AND a.dateActivite BETWEEN :debut AND :fin " +
                                "ORDER BY a.dateActivite DESC",
                        Activite.class
                ).setParameter("id", idUtilisateur)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getResultList());
    }
}
