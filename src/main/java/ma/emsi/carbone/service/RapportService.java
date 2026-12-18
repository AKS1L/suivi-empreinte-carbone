
package ma.emsi.carbone.service;

import ma.emsi.carbone.model.Rapport;
import ma.emsi.carbone.model.Utilisateur;
import ma.emsi.carbone.repository.ActiviteRepository;
import ma.emsi.carbone.repository.JpaExecutor;
import ma.emsi.carbone.repository.RapportRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

public class RapportService {

    private final ActiviteRepository activiteRepository;
    private final RapportRepository rapportRepository;

    public RapportService() {
        this.activiteRepository = new ActiviteRepository();
        this.rapportRepository = new RapportRepository();
    }

    public List<Rapport> listerRapports(int idUtilisateur) {
        return rapportRepository.findByUtilisateur(idUtilisateur);
    }

    public Rapport genererRapport(
            int idUtilisateur,
            LocalDate debut,
            LocalDate fin) {

        if (idUtilisateur <= 0) {
            throw new ValidationException("Identifiant utilisateur invalide.");
        }

        if (debut == null || fin == null) {
            throw new ValidationException(
                    "Les dates de début et de fin sont obligatoires."
            );
        }

        if (fin.isBefore(debut)) {
            throw new ValidationException(
                    "La date de fin doit être postérieure à la date de début."
            );
        }

        return JpaExecutor.inTransaction(em -> {

            Utilisateur utilisateur = em.find(
                    Utilisateur.class,
                    idUtilisateur
            );

            if (utilisateur == null) {
                throw new ValidationException("Utilisateur introuvable.");
            }

            BigDecimal totalEmissions =
                    activiteRepository.sumEmissionsByUtilisateurEtPeriode(
                            em,
                            idUtilisateur,
                            debut,
                            fin
                    );

            if (totalEmissions == null) {
                totalEmissions = BigDecimal.ZERO;
            }

            totalEmissions = totalEmissions.setScale(
                    4,
                    RoundingMode.HALF_UP
            );

            Rapport rapport = new Rapport();
            rapport.setPeriode(debut + " au " + fin);
            rapport.setTotalEmissions(totalEmissions);
            rapport.setUtilisateur(utilisateur);

            return rapportRepository.save(em, rapport);
        });
    }
}
