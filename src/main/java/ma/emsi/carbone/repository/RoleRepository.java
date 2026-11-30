
package ma.emsi.carbone.repository;

import jakarta.persistence.EntityManager;
import ma.emsi.carbone.model.Role;

import java.util.Optional;

public class RoleRepository extends GenericRepository<Role> {

    public RoleRepository() {
        super(Role.class);
    }

    public Optional<Role> findByNomRole(String nomRole) {
        return JpaExecutor.execute(em -> findByNomRole(em, nomRole));
    }

    public Optional<Role> findByNomRole(EntityManager em, String nomRole) {
        return em.createQuery(
                        "SELECT r FROM Role r WHERE r.nomRole = :nomRole",
                        Role.class
                ).setParameter("nomRole", nomRole)
                .getResultStream()
                .findFirst();
    }
}
