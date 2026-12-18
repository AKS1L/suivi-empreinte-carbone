
package ma.emsi.carbone.repository;

import jakarta.persistence.EntityManager;
import ma.emsi.carbone.model.FacteurEmission;

import java.util.List;
import java.util.Optional;

public class FacteurEmissionRepository
        extends GenericRepository<FacteurEmission> {

    public FacteurEmissionRepository() {
        super(FacteurEmission.class);
    }

    public Optional<FacteurEmission> findByNomFacteur(String nomFacteur) {
        return JpaExecutor.execute(em -> findByNomFacteur(em, nomFacteur));
    }

    public Optional<FacteurEmission> findByNomFacteur(
            EntityManager em, String nomFacteur) {

        return em.createQuery(
                        "SELECT f FROM FacteurEmission f WHERE f.nomFacteur = :nom",
                        FacteurEmission.class
                ).setParameter("nom", nomFacteur)
                .getResultStream()
                .findFirst();
    }

    public List<FacteurEmission> findByCategorie(Integer idCategorie) {
        return JpaExecutor.execute(em -> findByCategorie(em, idCategorie));
    }

    public List<FacteurEmission> findByCategorie(
            EntityManager em, Integer idCategorie) {

        return em.createQuery(
                        "SELECT f FROM FacteurEmission f " +
                                "WHERE f.categorie.idCategorie = :idCategorie",
                        FacteurEmission.class
                ).setParameter("idCategorie", idCategorie)
                .getResultList();
    }

    public boolean existsByIdAndCategorie(
            EntityManager em, Integer idFacteur, Integer idCategorie) {

        Long count = em.createQuery(
                        "SELECT COUNT(f) FROM FacteurEmission f " +
                                "WHERE f.idFacteur = :idFacteur " +
                                "AND f.categorie.idCategorie = :idCategorie",
                        Long.class
                ).setParameter("idFacteur", idFacteur)
                .setParameter("idCategorie", idCategorie)
                .getSingleResult();

        return count > 0;
    }

    public List<FacteurEmission> findAllAvecCategorie() {
        return JpaExecutor.execute(em -> em.createQuery(
                "SELECT f FROM FacteurEmission f " +
                        "JOIN FETCH f.categorie " +
                        "ORDER BY f.categorie.nomCategorie, f.nomFacteur",
                FacteurEmission.class
        ).getResultList());
    }
}
