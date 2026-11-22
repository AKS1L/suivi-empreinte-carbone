
package ma.emsi.carbone.service;

import ma.emsi.carbone.dao.ActiviteDAO;
import ma.emsi.carbone.dao.RapportDAO;
import ma.emsi.carbone.model.Activite;
import ma.emsi.carbone.model.Rapport;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class RapportService {

    private final ActiviteDAO activiteDAO;
    private final RapportDAO rapportDAO;

    public RapportService() {
        this.activiteDAO = new ActiviteDAO();
        this.rapportDAO = new RapportDAO();
    }

    public Rapport genererRapport(
            int idUtilisateur,
            LocalDate debut,
            LocalDate fin
    ) throws Exception {

        if (idUtilisateur <= 0) {
            throw new ValidationException("Invalid user ID.");
        }

        if (debut == null || fin == null || fin.isBefore(debut)) {
            throw new ValidationException("Invalid report period.");
        }

        List<Activite> activites =
                activiteDAO.findByUtilisateurEtPeriode(
                        idUtilisateur,
                        debut,
                        fin
                );

        BigDecimal totalEmissions = BigDecimal.ZERO;

        for (Activite activite : activites) {
            if (activite.getEmissionsCo2e() != null) {
                totalEmissions = totalEmissions.add(
                        activite.getEmissionsCo2e()
                );
            }
        }

        totalEmissions = totalEmissions.setScale(
                4,
                java.math.RoundingMode.HALF_UP
        );

        String periode = debut + " au " + fin;

        Rapport rapport = new Rapport(
                0,
                periode,
                totalEmissions,
                LocalDateTime.now(),
                idUtilisateur
        );

        return rapportDAO.save(rapport);
    }
}
