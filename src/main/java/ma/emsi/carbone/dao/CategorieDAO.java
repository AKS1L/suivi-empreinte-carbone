
package ma.emsi.carbone.dao;

import ma.emsi.carbone.model.Categorie;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CategorieDAO extends AbstractJdbcDAO<Categorie> {

    @Override
    protected String getTableName() {
        return "categorie";
    }

    @Override
    protected String getIdColumn() {
        return "id_categorie";
    }

    @Override
    protected String getInsertSQL() {
        return "INSERT INTO categorie (nom_categorie, description) VALUES (?, ?)";
    }

    @Override
    protected String getUpdateSQL() {
        return "UPDATE categorie SET nom_categorie = ?, description = ? "
                + "WHERE id_categorie = ?";
    }

    @Override
    protected void bindInsert(PreparedStatement ps, Categorie categorie)
            throws SQLException {
        ps.setString(1, categorie.getNomCategorie());
        ps.setString(2, categorie.getDescription());
    }

    @Override
    protected void bindUpdate(PreparedStatement ps, Categorie categorie)
            throws SQLException {
        bindInsert(ps, categorie);
    }

    @Override
    protected Categorie mapRow(ResultSet rs) throws SQLException {
        return new Categorie(
                rs.getInt("id_categorie"),
                rs.getString("nom_categorie"),
                rs.getString("description")
        );
    }

    @Override
    protected int getId(Categorie categorie) {
        return categorie.getIdCategorie();
    }

    @Override
    protected void setId(Categorie categorie, int id) {
        categorie.setIdCategorie(id);
    }
}
