
package ma.emsi.carbone.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Activite {

    private int idActivite;
    private String description;
    private BigDecimal quantite;
    private String unite;
    private LocalDate dateActivite;
    private BigDecimal emissionsCo2e;
    private BigDecimal facteurUtilise;
    private int idUtilisateur;
    private int idCategorie;
    private int idFacteur;

    public Activite() {}

    public Activite(int idActivite, String description, BigDecimal quantite,
                    String unite, LocalDate dateActivite,
                    BigDecimal emissionsCo2e, BigDecimal facteurUtilise,
                    int idUtilisateur, int idCategorie, int idFacteur) {
        this.idActivite = idActivite;
        this.description = description;
        this.quantite = quantite;
        this.unite = unite;
        this.dateActivite = dateActivite;
        this.emissionsCo2e = emissionsCo2e;
        this.facteurUtilise = facteurUtilise;
        this.idUtilisateur = idUtilisateur;
        this.idCategorie = idCategorie;
        this.idFacteur = idFacteur;
    }

    public int getIdActivite() { return idActivite; }
    public void setIdActivite(int idActivite) { this.idActivite = idActivite; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }

    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }

    public LocalDate getDateActivite() { return dateActivite; }
    public void setDateActivite(LocalDate dateActivite) {
        this.dateActivite = dateActivite;
    }

    public BigDecimal getEmissionsCo2e() { return emissionsCo2e; }
    public void setEmissionsCo2e(BigDecimal emissionsCo2e) {
        this.emissionsCo2e = emissionsCo2e;
    }

    public BigDecimal getFacteurUtilise() { return facteurUtilise; }
    public void setFacteurUtilise(BigDecimal facteurUtilise) {
        this.facteurUtilise = facteurUtilise;
    }

    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public int getIdCategorie() { return idCategorie; }
    public void setIdCategorie(int idCategorie) {
        this.idCategorie = idCategorie;
    }

    public int getIdFacteur() { return idFacteur; }
    public void setIdFacteur(int idFacteur) { this.idFacteur = idFacteur; }
}
