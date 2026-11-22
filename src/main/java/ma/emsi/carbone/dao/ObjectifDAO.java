
package ma.emsi.carbone.dao;

import ma.emsi.carbone.model.Objectif;
import ma.emsi.carbone.model.StatutObjectif;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ObjectifDAO extends AbstractJdbcDAO<Objectif> {

    @Override
    protected String getTableName() {
        return "objectif";
    }

    @Override
    protected String getIdColumn() {
        return "id_objectif";
    }

    @Override
    protected String getInsertSQL() {
        return "INSERT INTO objectif "
                + "(titre, valeur_cible, date_debut, date_fin, statut, id_utilisateur) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
    }

    @Override
    protected String getUpdateSQL() {
        return "UPDATE objectif SET titre = ?, valeur_cible = ?, "
                + "date_debut = ?, date_fin = ?, statut = ?, "
                + "id_utilisateur = ? WHERE id_objectif = ?";
    }

    @Override
    protected void bindInsert(PreparedStatement ps, Objectif objectif)
            throws SQLException {

        ps.setString(1, objectif.getTitre());
        ps.setBigDecimal(2, objectif.getValeurCible());

        ps.setDate(3, objectif.getDateDebut() == null
                ? null : Date.valueOf(objectif.getDateDebut()));

        ps.setDate(4, objectif.getDateFin() == null
                ? null : Date.valueOf(objectif.getDateFin()));

        ps.setString(5, objectif.getStatut().name());
        ps.setInt(6, objectif.getIdUtilisateur());
    }

    @Override
    protected void bindUpdate(PreparedStatement ps, Objectif objectif)
            throws SQLException {
        bindInsert(ps, objectif);
    }

    @Override
    protected Objectif mapRow(ResultSet rs) throws SQLException {

        Date debut = rs.getDate("date_debut");
        Date fin = rs.getDate("date_fin");

        return new Objectif(
                rs.getInt("id_objectif"),
                rs.getString("titre"),
                rs.getBigDecimal("valeur_cible"),
                debut == null ? null : debut.toLocalDate(),
                fin == null ? null : fin.toLocalDate(),
                StatutObjectif.valueOf(rs.getString("statut")),
                rs.getInt("id_utilisateur")
        );
    }

    @Override
    protected int getId(Objectif objectif) {
        return objectif.getIdObjectif();
    }

    @Override
    protected void setId(Objectif objectif, int id) {
        objectif.setIdObjectif(id);
    }
}
