
package ma.emsi.carbone.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FacteurEmission {

    private int idFacteur;
    private String nomFacteur;
    private String unite;
    private BigDecimal valeur;
    private String source;
    private LocalDate dateMiseAJour;
    private int idCategorie;

    public FacteurEmission() {}

    public FacteurEmission(int idFacteur, String nomFacteur, String unite,
                           BigDecimal valeur, String source,
                           LocalDate dateMiseAJour, int idCategorie) {
        this.idFacteur = idFacteur;
        this.nomFacteur = nomFacteur;
        this.unite = unite;
        this.valeur = valeur;
        this.source = source;
        this.dateMiseAJour = dateMiseAJour;
        this.idCategorie = idCategorie;
    }

    public int getIdFacteur() { return idFacteur; }
    public void setIdFacteur(int idFacteur) { this.idFacteur = idFacteur; }

    public String getNomFacteur() { return nomFacteur; }
    public void setNomFacteur(String nomFacteur) { this.nomFacteur = nomFacteur; }

    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }

    public BigDecimal getValeur() { return valeur; }
    public void setValeur(BigDecimal valeur) { this.valeur = valeur; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public LocalDate getDateMiseAJour() { return dateMiseAJour; }
    public void setDateMiseAJour(LocalDate dateMiseAJour) {
        this.dateMiseAJour = dateMiseAJour;
    }

    public int getIdCategorie() { return idCategorie; }
    public void setIdCategorie(int idCategorie) { this.idCategorie = idCategorie; }
}
