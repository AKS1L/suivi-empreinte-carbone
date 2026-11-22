
package ma.emsi.carbone.dao;

import ma.emsi.carbone.model.Role;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RoleDAO extends AbstractJdbcDAO<Role> {

    @Override
    protected String getTableName() {
        return "role";
    }

    @Override
    protected String getIdColumn() {
        return "id_role";
    }

    @Override
    protected String getInsertSQL() {
        return "INSERT INTO role (nom_role, description) VALUES (?, ?)";
    }

    @Override
    protected String getUpdateSQL() {
        return "UPDATE role SET nom_role = ?, description = ? WHERE id_role = ?";
    }

    @Override
    protected void bindInsert(PreparedStatement ps, Role role)
            throws SQLException {
        ps.setString(1, role.getNomRole());
        ps.setString(2, role.getDescription());
    }

    @Override
    protected void bindUpdate(PreparedStatement ps, Role role)
            throws SQLException {
        bindInsert(ps, role);
    }

    @Override
    protected Role mapRow(ResultSet rs) throws SQLException {
        return new Role(
                rs.getInt("id_role"),
                rs.getString("nom_role"),
                rs.getString("description")
        );
    }

    @Override
    protected int getId(Role role) {
        return role.getIdRole();
    }

    @Override
    protected void setId(Role role, int id) {
        role.setIdRole(id);
    }
}
