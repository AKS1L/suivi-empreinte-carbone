
package ma.emsi.carbone.service;

import ma.emsi.carbone.model.Objectif;
import ma.emsi.carbone.model.StatutObjectif;
import ma.emsi.carbone.model.Utilisateur;
import ma.emsi.carbone.repository.JpaExecutor;
import ma.emsi.carbone.repository.ObjectifRepository;
import java.util.List;

import java.math.BigDecimal;

public class ObjectifService {

    private final ObjectifRepository objectifRepository;

    public ObjectifService() {
        this.objectifRepository = new ObjectifRepository();
    }

    public Objectif ajouterObjectif(Objectif objectif) {

        validerObjectif(objectif);

        return JpaExecutor.inTransaction(em -> {

            Utilisateur utilisateur = em.find(
                    Utilisateur.class,
                    objectif.getUtilisateur().getIdUtilisateur()
            );

            if (utilisateur == null) {
                throw new ValidationException("Utilisateur introuvable.");
            }

            if (objectif.getStatut() == null) {
                objectif.setStatut(StatutObjectif.EN_COURS);
            }

            objectif.setUtilisateur(utilisateur);

            return objectifRepository.save(em, objectif);
        });
    }

    public boolean modifierObjectif(Objectif objectif) {

        if (objectif == null ||
                objectif.getIdObjectif() == null ||
                objectif.getIdObjectif() <= 0) {
            throw new ValidationException("Identifiant d'objectif invalide.");
        }

        validerObjectif(objectif);

        return JpaExecutor.inTransaction(em -> {

            Objectif existant = em.find(
                    Objectif.class,
                    objectif.getIdObjectif()
            );

            if (existant == null) {
                return false;
            }

            Utilisateur utilisateur = em.find(
                    Utilisateur.class,
                    objectif.getUtilisateur().getIdUtilisateur()
            );

            if (utilisateur == null) {
                throw new ValidationException("Utilisateur introuvable.");
            }

            existant.setTitre(objectif.getTitre());
            existant.setValeurCible(objectif.getValeurCible());
            existant.setDateDebut(objectif.getDateDebut());
            existant.setDateFin(objectif.getDateFin());
            existant.setStatut(objectif.getStatut() == null
                    ? StatutObjectif.EN_COURS
                    : objectif.getStatut());
            existant.setUtilisateur(utilisateur);

            objectifRepository.update(em, existant);

            return true;
        });
    }

    public boolean supprimerObjectif(Integer idObjectif) {

        if (idObjectif == null || idObjectif <= 0) {
            throw new ValidationException("Identifiant d'objectif invalide.");
        }

        return JpaExecutor.inTransaction(
                em -> objectifRepository.delete(em, idObjectif)
        );
    }

    private void validerObjectif(Objectif objectif) {

        if (objectif == null) {
            throw new ValidationException("L'objectif est obligatoire.");
        }

        if (objectif.getTitre() == null || objectif.getTitre().isBlank()) {
            throw new ValidationException("Le titre est obligatoire.");
        }

        if (objectif.getValeurCible() == null
                || objectif.getValeurCible().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException(
                    "La valeur cible doit être positive."
            );
        }

        if (objectif.getDateDebut() == null
                || objectif.getDateFin() == null) {
            throw new ValidationException(
                    "Les dates de début et de fin sont obligatoires."
            );
        }

        if (objectif.getDateFin().isBefore(objectif.getDateDebut())) {
            throw new ValidationException(
                    "La date de fin doit être postérieure à la date de début."
            );
        }

        if (objectif.getUtilisateur() == null
                || objectif.getUtilisateur().getIdUtilisateur() == null
                || objectif.getUtilisateur().getIdUtilisateur() <= 0) {
            throw new ValidationException("Utilisateur invalide.");
        }
    }

    public List<Objectif> listerObjectifs(int idUtilisateur) {
        return objectifRepository.findByUtilisateur(idUtilisateur);
    }
}
