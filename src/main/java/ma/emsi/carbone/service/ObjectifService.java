
package ma.emsi.carbone.service;

import ma.emsi.carbone.dao.ObjectifDAO;
import ma.emsi.carbone.model.Objectif;
import ma.emsi.carbone.model.StatutObjectif;

import java.math.BigDecimal;

public class ObjectifService {

    private final ObjectifDAO objectifDAO;

    public ObjectifService() {
        this.objectifDAO = new ObjectifDAO();
    }

    public Objectif ajouterObjectif(Objectif objectif)
            throws Exception {

        validerObjectif(objectif);

        if (objectif.getStatut() == null) {
            objectif.setStatut(StatutObjectif.EN_COURS);
        }

        return objectifDAO.save(objectif);
    }

    public boolean modifierObjectif(Objectif objectif)
            throws Exception {

        if (objectif == null || objectif.getIdObjectif() <= 0) {
            throw new ValidationException("Invalid objective.");
        }

        validerObjectif(objectif);

        return objectifDAO.update(objectif);
    }

    public boolean supprimerObjectif(int id) throws Exception {

        if (id <= 0) {
            throw new ValidationException("Invalid objective ID.");
        }

        return objectifDAO.delete(id);
    }

    private void validerObjectif(Objectif objectif)
            throws ValidationException {

        if (objectif == null) {
            throw new ValidationException("Objective is required.");
        }

        if (objectif.getTitre() == null
                || objectif.getTitre().isBlank()) {
            throw new ValidationException("Objective title is required.");
        }

        if (objectif.getValeurCible() == null
                || objectif.getValeurCible().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException(
                    "Target value must be greater than zero."
            );
        }

        if (objectif.getDateDebut() == null
                || objectif.getDateFin() == null) {
            throw new ValidationException(
                    "Start and end dates are required."
            );
        }

        if (objectif.getDateFin().isBefore(objectif.getDateDebut())) {
            throw new ValidationException(
                    "End date cannot be before start date."
            );
        }

        if (objectif.getIdUtilisateur() <= 0) {
            throw new ValidationException("User is required.");
        }
    }
}
