
package ma.emsi.carbone.dao;

import ma.emsi.carbone.model.Rapport;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class RapportDAO extends AbstractJdbcDAO<Rapport> {

    @Override
    protected String getTableName() {
        return "rapport";
    }

    @Override
    protected String getIdColumn() {
        return "id_rapport";
    }

    @Override
    protected String getInsertSQL() {
        return "INSERT INTO rapport "
                + "(periode, total_emissions, date_generation, id_utilisateur) "
                + "VALUES (?, ?, ?, ?)";
    }

    @Override
    protected String getUpdateSQL() {
        return "UPDATE rapport SET periode = ?, total_emissions = ?, "
                + "date_generation = ?, id_utilisateur = ? "
                + "WHERE id_rapport = ?";
    }

    @Override
    protected void bindInsert(PreparedStatement ps, Rapport rapport)
            throws SQLException {

        ps.setString(1, rapport.getPeriode());
        ps.setBigDecimal(2, rapport.getTotalEmissions());

        ps.setTimestamp(3, rapport.getDateGeneration() == null
                ? null : Timestamp.valueOf(rapport.getDateGeneration()));

        ps.setInt(4, rapport.getIdUtilisateur());
    }

    @Override
    protected void bindUpdate(PreparedStatement ps, Rapport rapport)
            throws SQLException {
        bindInsert(ps, rapport);
    }

    @Override
    protected Rapport mapRow(ResultSet rs) throws SQLException {

        Timestamp timestamp = rs.getTimestamp("date_generation");

        return new Rapport(
                rs.getInt("id_rapport"),
                rs.getString("periode"),
                rs.getBigDecimal("total_emissions"),
                timestamp == null ? null : timestamp.toLocalDateTime(),
                rs.getInt("id_utilisateur")
        );
    }

    @Override
    protected int getId(Rapport rapport) {
        return rapport.getIdRapport();
    }

    @Override
    protected void setId(Rapport rapport, int id) {
        rapport.setIdRapport(id);
    }
}
