
package ma.emsi.carbone.service;

import ma.emsi.carbone.dao.ActiviteDAO;
import ma.emsi.carbone.dao.FacteurEmissionDAO;
import ma.emsi.carbone.model.Activite;
import ma.emsi.carbone.model.FacteurEmission;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ActiviteService {

    private final ActiviteDAO activiteDAO;
    private final FacteurEmissionDAO facteurDAO;
    private final CalculateurEmission calculateur;

    public ActiviteService() {
        this.activiteDAO = new ActiviteDAO();
        this.facteurDAO = new FacteurEmissionDAO();
        this.calculateur = new CalculateurEmission();
    }

    public Activite ajouterActivite(Activite activite)
            throws Exception {

        validerActivite(activite);

        FacteurEmission facteur = facteurDAO
                .findById(activite.getIdFacteur())
                .orElseThrow(() -> new ValidationException(
                        "Emission factor not found."
                ));

        if (facteur.getIdCategorie() != activite.getIdCategorie()) {
            throw new ValidationException(
                    "The emission factor does not belong to this category."
            );
        }

        BigDecimal emissions = calculateur.calculer(
                activite.getQuantite(),
                facteur.getValeur()
        );

        // Keep a snapshot of the factor used for this activity.
        activite.setFacteurUtilise(facteur.getValeur());
        activite.setEmissionsCo2e(emissions);

        return activiteDAO.save(activite);
    }

    public boolean modifierActivite(Activite activite)
            throws Exception {

        if (activite.getIdActivite() <= 0) {
            throw new ValidationException("Invalid activity ID.");
        }

        validerActivite(activite);

        FacteurEmission facteur = facteurDAO
                .findById(activite.getIdFacteur())
                .orElseThrow(() -> new ValidationException(
                        "Emission factor not found."
                ));

        if (facteur.getIdCategorie() != activite.getIdCategorie()) {
            throw new ValidationException(
                    "The emission factor does not belong to this category."
            );
        }

        activite.setFacteurUtilise(facteur.getValeur());

        activite.setEmissionsCo2e(
                calculateur.calculer(
                        activite.getQuantite(),
                        facteur.getValeur()
                )
        );

        return activiteDAO.update(activite);
    }

    public boolean supprimerActivite(int id) throws Exception {

        if (id <= 0) {
            throw new ValidationException("Invalid activity ID.");
        }

        return activiteDAO.delete(id);
    }

    private void validerActivite(Activite activite)
            throws ValidationException {

        if (activite == null) {
            throw new ValidationException("Activity is required.");
        }

        if (activite.getDescription() == null
                || activite.getDescription().isBlank()) {
            throw new ValidationException(
                    "Activity description is required."
            );
        }

        if (activite.getQuantite() == null
                || activite.getQuantite().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException(
                    "Quantity must be greater than zero."
            );
        }

        if (activite.getIdUtilisateur() <= 0
                || activite.getIdCategorie() <= 0
                || activite.getIdFacteur() <= 0) {
            throw new ValidationException(
                    "User, category and emission factor are required."
            );
        }

        if (activite.getDateActivite() == null
                || activite.getDateActivite().isAfter(LocalDate.now())) {
            throw new ValidationException(
                    "Activity date is required and cannot be in the future."
            );
        }
    }
}
