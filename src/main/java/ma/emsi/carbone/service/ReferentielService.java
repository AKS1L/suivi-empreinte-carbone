package ma.emsi.carbone.service;

import ma.emsi.carbone.model.Categorie;
import ma.emsi.carbone.model.FacteurEmission;
import ma.emsi.carbone.repository.CategorieRepository;
import ma.emsi.carbone.repository.FacteurEmissionRepository;
import ma.emsi.carbone.repository.JpaExecutor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ReferentielService {

    private final CategorieRepository categorieRepository;
    private final FacteurEmissionRepository facteurRepository;

    public ReferentielService() {
        this.categorieRepository = new CategorieRepository();
        this.facteurRepository = new FacteurEmissionRepository();
    }

    public List<Categorie> listerCategories() {
        return categorieRepository.findAll();
    }

    public List<FacteurEmission> listerFacteurs() {
        return facteurRepository.findAllAvecCategorie();
    }

    public List<FacteurEmission> facteursDeCategorie(Integer idCategorie) {
        return facteurRepository.findByCategorie(idCategorie);
    }

    public FacteurEmission ajouterFacteur(FacteurEmission facteur, Integer idCategorie) {

        validerFacteur(facteur, idCategorie);

        return JpaExecutor.inTransaction(em -> {

            if (facteurRepository.findByNomFacteur(em, facteur.getNomFacteur()).isPresent()) {
                throw new ValidationException("Ce facteur existe déjà.");
            }

            Categorie categorie = em.find(Categorie.class, idCategorie);
            if (categorie == null) {
                throw new ValidationException("Catégorie introuvable.");
            }

            facteur.setCategorie(categorie);
            facteur.setDateMiseAJour(LocalDate.now());

            return facteurRepository.save(em, facteur);
        });
    }

    public boolean modifierFacteur(FacteurEmission facteur, Integer idCategorie) {

        if (facteur.getIdFacteur() == null) {
            throw new ValidationException("Identifiant de facteur invalide.");
        }
        validerFacteur(facteur, idCategorie);

        return JpaExecutor.inTransaction(em -> {

            FacteurEmission existant = em.find(FacteurEmission.class, facteur.getIdFacteur());
            if (existant == null) {
                return false;
            }

            Categorie categorie = em.find(Categorie.class, idCategorie);
            if (categorie == null) {
                throw new ValidationException("Catégorie introuvable.");
            }

            existant.setNomFacteur(facteur.getNomFacteur());
            existant.setUnite(facteur.getUnite());
            existant.setValeur(facteur.getValeur());
            existant.setSource(facteur.getSource());
            existant.setDateMiseAJour(LocalDate.now());
            existant.setCategorie(categorie);

            return true;
        });
    }

    public boolean supprimerFacteur(Integer idFacteur) {
        try {
            return JpaExecutor.inTransaction(em -> facteurRepository.delete(em, idFacteur));
        } catch (RuntimeException e) {
            throw new ValidationException(
                    "Suppression impossible : ce facteur est utilisé par des activités.", e
            );
        }
    }

    private void validerFacteur(FacteurEmission facteur, Integer idCategorie) {

        if (facteur.getNomFacteur() == null || facteur.getNomFacteur().isBlank()) {
            throw new ValidationException("Le nom du facteur est obligatoire.");
        }
        if (facteur.getUnite() == null || facteur.getUnite().isBlank()) {
            throw new ValidationException("L'unité est obligatoire.");
        }
        if (facteur.getValeur() == null || facteur.getValeur().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("La valeur doit être positive ou nulle.");
        }
        if (idCategorie == null) {
            throw new ValidationException("La catégorie est obligatoire.");
        }
    }

    public Categorie ajouterCategorie(String nom) {

        if (nom == null || nom.isBlank()) {
            throw new ValidationException("Le nom de la catégorie est obligatoire.");
        }
        if (nom.length() > 50) {
            throw new ValidationException("Le nom de la catégorie ne doit pas dépasser 50 caractères.");
        }

        return JpaExecutor.inTransaction(em -> {

            if (categorieRepository.findByNomCategorie(em, nom).isPresent()) {
                throw new ValidationException("Cette catégorie existe déjà.");
            }

            Categorie categorie = new Categorie();
            categorie.setNomCategorie(nom);

            return categorieRepository.save(em, categorie);
        });
    }
}