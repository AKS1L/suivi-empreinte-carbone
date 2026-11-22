
package ma.emsi.carbone.dao;

import ma.emsi.carbone.model.FacteurEmission;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FacteurEmissionDAO extends AbstractJdbcDAO<FacteurEmission> {

    @Override
    protected String getTableName() {
        return "facteur_emission";
    }

    @Override
    protected String getIdColumn() {
        return "id_facteur";
    }

    @Override
    protected String getInsertSQL() {
        return "INSERT INTO facteur_emission "
                + "(nom_facteur, unite, valeur, source, date_mise_a_jour, id_categorie) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
    }

    @Override
    protected String getUpdateSQL() {
        return "UPDATE facteur_emission SET nom_facteur = ?, unite = ?, "
                + "valeur = ?, source = ?, date_mise_a_jour = ?, id_categorie = ? "
                + "WHERE id_facteur = ?";
    }

    @Override
    protected void bindInsert(PreparedStatement ps, FacteurEmission facteur)
            throws SQLException {

        ps.setString(1, facteur.getNomFacteur());
        ps.setString(2, facteur.getUnite());
        ps.setBigDecimal(3, facteur.getValeur());
        ps.setString(4, facteur.getSource());

        ps.setDate(5, facteur.getDateMiseAJour() == null
                ? null : Date.valueOf(facteur.getDateMiseAJour()));

        ps.setInt(6, facteur.getIdCategorie());
    }

    @Override
    protected void bindUpdate(PreparedStatement ps, FacteurEmission facteur)
            throws SQLException {
        bindInsert(ps, facteur);
    }

    @Override
    protected FacteurEmission mapRow(ResultSet rs) throws SQLException {

        Date date = rs.getDate("date_mise_a_jour");

        return new FacteurEmission(
                rs.getInt("id_facteur"),
                rs.getString("nom_facteur"),
                rs.getString("unite"),
                rs.getBigDecimal("valeur"),
                rs.getString("source"),
                date == null ? null : date.toLocalDate(),
                rs.getInt("id_categorie")
        );
    }

    @Override
    protected int getId(FacteurEmission facteur) {
        return facteur.getIdFacteur();
    }

    @Override
    protected void setId(FacteurEmission facteur, int id) {
        facteur.setIdFacteur(id);
    }
}
