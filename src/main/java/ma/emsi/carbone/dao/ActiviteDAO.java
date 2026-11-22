
package ma.emsi.carbone.dao;

import ma.emsi.carbone.model.Activite;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import ma.emsi.carbone.database.DatabaseConnection;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class ActiviteDAO extends AbstractJdbcDAO<Activite> {

    @Override
    protected String getTableName() {
        return "activite";
    }

    @Override
    protected String getIdColumn() {
        return "id_activite";
    }

    @Override
    protected String getInsertSQL() {
        return "INSERT INTO activite "
                + "(description, quantite, unite, date_activite, "
                + "emissions_co2e, facteur_utilise, id_utilisateur, "
                + "id_categorie, id_facteur) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }

    @Override
    protected String getUpdateSQL() {
        return "UPDATE activite SET description = ?, quantite = ?, "
                + "unite = ?, date_activite = ?, emissions_co2e = ?, "
                + "facteur_utilise = ?, id_utilisateur = ?, "
                + "id_categorie = ?, id_facteur = ? WHERE id_activite = ?";
    }

    @Override
    protected void bindInsert(PreparedStatement ps, Activite activite)
            throws SQLException {

        ps.setString(1, activite.getDescription());
        ps.setBigDecimal(2, activite.getQuantite());
        ps.setString(3, activite.getUnite());

        ps.setDate(4, activite.getDateActivite() == null
                ? null : Date.valueOf(activite.getDateActivite()));

        ps.setBigDecimal(5, activite.getEmissionsCo2e());
        ps.setBigDecimal(6, activite.getFacteurUtilise());
        ps.setInt(7, activite.getIdUtilisateur());
        ps.setInt(8, activite.getIdCategorie());
        ps.setInt(9, activite.getIdFacteur());
    }

    @Override
    protected void bindUpdate(PreparedStatement ps, Activite activite)
            throws SQLException {
        bindInsert(ps, activite);
    }

    @Override
    protected Activite mapRow(ResultSet rs) throws SQLException {

        Date date = rs.getDate("date_activite");

        return new Activite(
                rs.getInt("id_activite"),
                rs.getString("description"),
                rs.getBigDecimal("quantite"),
                rs.getString("unite"),
                date == null ? null : date.toLocalDate(),
                rs.getBigDecimal("emissions_co2e"),
                rs.getBigDecimal("facteur_utilise"),
                rs.getInt("id_utilisateur"),
                rs.getInt("id_categorie"),
                rs.getInt("id_facteur")
        );
    }

    @Override
    protected int getId(Activite activite) {
        return activite.getIdActivite();
    }

    @Override
    protected void setId(Activite activite, int id) {
        activite.setIdActivite(id);
    }

    public List<Activite> findByUtilisateurEtPeriode(
            int idUtilisateur,
            java.time.LocalDate debut,
            java.time.LocalDate fin
    ) throws SQLException {

        String sql = "SELECT * FROM activite "
                + "WHERE id_utilisateur = ? "
                + "AND date_activite BETWEEN ? AND ? "
                + "ORDER BY date_activite";

        List<Activite> activites = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, idUtilisateur);
            ps.setDate(2, java.sql.Date.valueOf(debut));
            ps.setDate(3, java.sql.Date.valueOf(fin));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    activites.add(mapRow(rs));
                }
            }
        }

        return activites;
    }
}
