
package ma.emsi.carbone.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Rapport {

    private int idRapport;
    private String periode;
    private BigDecimal totalEmissions;
    private LocalDateTime dateGeneration;
    private int idUtilisateur;

    public Rapport() {}

    public Rapport(int idRapport, String periode, BigDecimal totalEmissions,
                   LocalDateTime dateGeneration, int idUtilisateur) {
        this.idRapport = idRapport;
        this.periode = periode;
        this.totalEmissions = totalEmissions;
        this.dateGeneration = dateGeneration;
        this.idUtilisateur = idUtilisateur;
    }

    public int getIdRapport() { return idRapport; }
    public void setIdRapport(int idRapport) { this.idRapport = idRapport; }

    public String getPeriode() { return periode; }
    public void setPeriode(String periode) { this.periode = periode; }

    public BigDecimal getTotalEmissions() { return totalEmissions; }
    public void setTotalEmissions(BigDecimal totalEmissions) {
        this.totalEmissions = totalEmissions;
    }

    public LocalDateTime getDateGeneration() { return dateGeneration; }
    public void setDateGeneration(LocalDateTime dateGeneration) {
        this.dateGeneration = dateGeneration;
    }

    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }
}
