
package ma.emsi.carbone.repository;

import ma.emsi.carbone.model.Role;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RoleRepositoryTest {

    private final RoleRepository roleRepository = new RoleRepository();

    @Test
    void shouldPerformCompleteCrudOperations() {

        // 1. CREATE
        String uniqueName = "T" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10);

        Role role = new Role();
        role.setNomRole(uniqueName);
        role.setDescription("Integration test role");

        Role saved = roleRepository.save(role);

        assertNotNull(saved.getIdRole());
        Integer id = saved.getIdRole();

        // 2. READ
        Role found = roleRepository.findById(id);

        assertNotNull(found);
        assertEquals(uniqueName, found.getNomRole());

        // 3. UPDATE
        found.setDescription("Updated integration test role");

        roleRepository.update(found);

        Role updated = roleRepository.findById(id);

        assertEquals(
                "Updated integration test role",
                updated.getDescription()
        );

        // 4. DELETE
        assertTrue(roleRepository.delete(id));
        assertNull(roleRepository.findById(id));
    }
}
