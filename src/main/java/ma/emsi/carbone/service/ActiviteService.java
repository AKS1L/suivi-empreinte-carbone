
package ma.emsi.carbone.service;

import jakarta.persistence.EntityManager;
import ma.emsi.carbone.model.Activite;
import ma.emsi.carbone.model.FacteurEmission;
import ma.emsi.carbone.model.Utilisateur;
import ma.emsi.carbone.model.Categorie;
import ma.emsi.carbone.repository.ActiviteRepository;
import ma.emsi.carbone.repository.FacteurEmissionRepository;
import ma.emsi.carbone.repository.JpaExecutor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ActiviteService {

    private final ActiviteRepository activiteRepository;
    private final FacteurEmissionRepository facteurEmissionRepository;
    private final CalculateurEmission calculateurEmission;

    public ActiviteService() {
        this.activiteRepository = new ActiviteRepository();
        this.facteurEmissionRepository = new FacteurEmissionRepository();
        this.calculateurEmission = new CalculateurEmission();
    }

    public List<Activite> listerActivites(int idUtilisateur) {
        return activiteRepository.findByUtilisateurAvecDetails(idUtilisateur);
    }

    public Activite ajouterActivite(Activite activite) {

        validerActivite(activite);

        return JpaExecutor.inTransaction(em -> {

            FacteurEmission facteur = chargerFacteurEtVerifierCategorie(
                    em,
                    activite
            );

            Utilisateur utilisateur = em.find(
                    Utilisateur.class,
                    activite.getUtilisateur().getIdUtilisateur()
            );

            if (utilisateur == null) {
                throw new ValidationException("Utilisateur introuvable.");
            }

            Categorie categorie = em.find(
                    Categorie.class,
                    activite.getCategorie().getIdCategorie()
            );

            if (categorie == null) {
                throw new ValidationException("Catégorie introuvable.");
            }

            appliquerCalcul(activite, facteur);

            activite.setUtilisateur(utilisateur);
            activite.setCategorie(categorie);
            activite.setFacteurEmission(facteur);

            return activiteRepository.save(em, activite);
        });
    }

    public boolean modifierActivite(Activite activite) {

        if (activite == null ||
                activite.getIdActivite() == null ||
                activite.getIdActivite() <= 0) {
            throw new ValidationException("Identifiant d'activité invalide.");
        }

        validerActivite(activite);

        return JpaExecutor.inTransaction(em -> {

            Activite existante = em.find(
                    Activite.class,
                    activite.getIdActivite()
            );

            if (existante == null) {
                return false;
            }

            FacteurEmission facteur = chargerFacteurEtVerifierCategorie(
                    em,
                    activite
            );

            Utilisateur utilisateur = em.find(
                    Utilisateur.class,
                    activite.getUtilisateur().getIdUtilisateur()
            );

            if (utilisateur == null) {
                throw new ValidationException("Utilisateur introuvable.");
            }

            Categorie categorie = em.find(
                    Categorie.class,
                    activite.getCategorie().getIdCategorie()
            );

            if (categorie == null) {
                throw new ValidationException("Catégorie introuvable.");
            }

            appliquerCalcul(activite, facteur);

            existante.setDescription(activite.getDescription());
            existante.setQuantite(activite.getQuantite());
            existante.setUnite(activite.getUnite());
            existante.setDateActivite(activite.getDateActivite());
            existante.setEmissionsCo2e(activite.getEmissionsCo2e());
            existante.setFacteurUtilise(activite.getFacteurUtilise());
            existante.setUtilisateur(utilisateur);
            existante.setCategorie(categorie);
            existante.setFacteurEmission(facteur);

            activiteRepository.update(em, existante);

            return true;
        });
    }

    public boolean supprimerActivite(Integer idActivite) {

        if (idActivite == null || idActivite <= 0) {
            throw new ValidationException("Identifiant d'activité invalide.");
        }

        return JpaExecutor.inTransaction(
                em -> activiteRepository.delete(em, idActivite)
        );
    }

    private FacteurEmission chargerFacteurEtVerifierCategorie(
            EntityManager em,
            Activite activite) {

        Integer idFacteur =
                activite.getFacteurEmission().getIdFacteur();

        Integer idCategorie =
                activite.getCategorie().getIdCategorie();

        FacteurEmission facteur = em.find(FacteurEmission.class, idFacteur);

        if (facteur == null) {
            throw new ValidationException("Facteur d'émission introuvable.");
        }

        boolean correspondance =
                facteurEmissionRepository.existsByIdAndCategorie(
                        em,
                        idFacteur,
                        idCategorie
                );

        if (!correspondance) {
            throw new ValidationException(
                    "Le facteur d'émission ne correspond pas à cette catégorie."
            );
        }

        return facteur;
    }

    private void appliquerCalcul(
            Activite activite,
            FacteurEmission facteur) {

        BigDecimal facteurValeur = facteur.getValeur();

        BigDecimal emissions = calculateurEmission.calculer(
                activite.getQuantite(),
                facteurValeur
        );

        activite.setFacteurUtilise(facteurValeur);
        activite.setEmissionsCo2e(emissions);
    }

    private void validerActivite(Activite activite) {

        if (activite == null) {
            throw new ValidationException("L'activité est obligatoire.");
        }

        if (activite.getDescription() == null
                || activite.getDescription().isBlank()) {
            throw new ValidationException("La description est obligatoire.");
        }

        if (activite.getQuantite() == null
                || activite.getQuantite().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("La quantité doit être positive.");
        }

        if (activite.getUnite() == null || activite.getUnite().isBlank()) {
            throw new ValidationException("L'unité est obligatoire.");
        }

        if (activite.getDateActivite() == null) {
            throw new ValidationException("La date est obligatoire.");
        }

        if (activite.getDateActivite().isAfter(LocalDate.now())) {
            throw new ValidationException(
                    "La date de l'activité ne peut pas être dans le futur."
            );
        }

        if (activite.getUtilisateur() == null
                || activite.getUtilisateur().getIdUtilisateur() == null
                || activite.getUtilisateur().getIdUtilisateur() <= 0) {
            throw new ValidationException("Utilisateur invalide.");
        }

        if (activite.getCategorie() == null
                || activite.getCategorie().getIdCategorie() == null
                || activite.getCategorie().getIdCategorie() <= 0) {
            throw new ValidationException("Catégorie invalide.");
        }

        if (activite.getFacteurEmission() == null
                || activite.getFacteurEmission().getIdFacteur() == null
                || activite.getFacteurEmission().getIdFacteur() <= 0) {
            throw new ValidationException("Facteur d'émission invalide.");
        }
    }
}
