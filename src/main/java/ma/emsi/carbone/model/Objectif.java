
package ma.emsi.carbone.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Objectif {

    private int idObjectif;
    private String titre;
    private BigDecimal valeurCible;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutObjectif statut;
    private int idUtilisateur;

    public Objectif() {}

    public Objectif(int idObjectif, String titre, BigDecimal valeurCible,
                    LocalDate dateDebut, LocalDate dateFin,
                    StatutObjectif statut, int idUtilisateur) {
        this.idObjectif = idObjectif;
        this.titre = titre;
        this.valeurCible = valeurCible;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statut = statut;
        this.idUtilisateur = idUtilisateur;
    }

    public int getIdObjectif() { return idObjectif; }
    public void setIdObjectif(int idObjectif) { this.idObjectif = idObjectif; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public BigDecimal getValeurCible() { return valeurCible; }
    public void setValeurCible(BigDecimal valeurCible) {
        this.valeurCible = valeurCible;
    }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutObjectif getStatut() { return statut; }
    public void setStatut(StatutObjectif statut) {
        this.statut = statut;
    }

    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }
}
