
package ma.emsi.carbone.repository;

import jakarta.persistence.EntityManager;
import ma.emsi.carbone.model.Categorie;

import java.util.Optional;

public class CategorieRepository extends GenericRepository<Categorie> {

    public CategorieRepository() {
        super(Categorie.class);
    }

    public Optional<Categorie> findByNomCategorie(String nomCategorie) {
        return JpaExecutor.execute(em -> findByNomCategorie(em, nomCategorie));
    }

    public Optional<Categorie> findByNomCategorie(
            EntityManager em, String nomCategorie) {

        return em.createQuery(
                        "SELECT c FROM Categorie c WHERE c.nomCategorie = :nom",
                        Categorie.class
                ).setParameter("nom", nomCategorie)
                .getResultStream()
                .findFirst();
    }
}
