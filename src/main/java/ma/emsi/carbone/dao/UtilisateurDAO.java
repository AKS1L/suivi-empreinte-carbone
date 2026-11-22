
package ma.emsi.carbone.dao;

import ma.emsi.carbone.model.Utilisateur;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import ma.emsi.carbone.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Optional;

public class UtilisateurDAO extends AbstractJdbcDAO<Utilisateur> {

    @Override
    protected String getTableName() {
        return "utilisateur";
    }

    @Override
    protected String getIdColumn() {
        return "id_utilisateur";
    }

    @Override
    protected String getInsertSQL() {
        return "INSERT INTO utilisateur "
                + "(nom, email, mot_de_passe, date_inscription, id_role) "
                + "VALUES (?, ?, ?, ?, ?)";
    }

    @Override
    protected String getUpdateSQL() {
        return "UPDATE utilisateur SET nom = ?, email = ?, "
                + "mot_de_passe = ?, date_inscription = ?, id_role = ? "
                + "WHERE id_utilisateur = ?";
    }

    @Override
    protected void bindInsert(PreparedStatement ps, Utilisateur user)
            throws SQLException {

        ps.setString(1, user.getNom());
        ps.setString(2, user.getEmail());
        ps.setString(3, user.getMotDePasse());

        if (user.getDateInscription() == null) {
            ps.setTimestamp(4, null);
        } else {
            ps.setTimestamp(4, Timestamp.valueOf(user.getDateInscription()));
        }

        ps.setInt(5, user.getIdRole());
    }

    @Override
    protected void bindUpdate(PreparedStatement ps, Utilisateur user)
            throws SQLException {
        bindInsert(ps, user);
    }

    @Override
    protected Utilisateur mapRow(ResultSet rs) throws SQLException {

        Timestamp timestamp = rs.getTimestamp("date_inscription");

        return new Utilisateur(
                rs.getInt("id_utilisateur"),
                rs.getString("nom"),
                rs.getString("email"),
                rs.getString("mot_de_passe"),
                timestamp == null ? null : timestamp.toLocalDateTime(),
                rs.getInt("id_role")
        );
    }

    @Override
    protected int getId(Utilisateur user) {
        return user.getIdUtilisateur();
    }

    @Override
    protected void setId(Utilisateur user, int id) {
        user.setIdUtilisateur(id);
    }

    public Optional<Utilisateur> findByEmail(String email) throws SQLException {

        String sql = "SELECT * FROM utilisateur WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }

        return Optional.empty();
    }
}
