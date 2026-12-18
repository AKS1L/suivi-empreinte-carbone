package ma.emsi.carbone.service;

import ma.emsi.carbone.model.Activite;
import ma.emsi.carbone.model.Objectif;
import ma.emsi.carbone.model.StatutObjectif;
import ma.emsi.carbone.repository.ActiviteRepository;
import ma.emsi.carbone.repository.ObjectifRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class TableauDeBordService {

    private static final double SEUIL_ALERTE = 0.8;

    private final ActiviteRepository activiteRepository;
    private final ObjectifRepository objectifRepository;

    public TableauDeBordService() {
        this.activiteRepository = new ActiviteRepository();
        this.objectifRepository = new ObjectifRepository();
    }

    public record Statistiques(
            BigDecimal total,
            BigDecimal moyenneJournaliere,
            int nombreActivites,
            String categorieDominante,
            Map<String, BigDecimal> parCategorie,
            Map<LocalDate, BigDecimal> parJour
    ) {
    }

    public enum NiveauAlerte {
        OK("Dans la cible"),
        ATTENTION("Proche de la limite"),
        DEPASSE("Objectif dépassé"),
        ATTEINT("Objectif atteint");

        private final String libelle;

        NiveauAlerte(String libelle) {
            this.libelle = libelle;
        }

        public String getLibelle() {
            return libelle;
        }
    }

    public record ProgressionObjectif(
            Objectif objectif,
            BigDecimal consomme,
            double ratio,
            NiveauAlerte niveau
    ) {
    }

    public Statistiques statistiques(Integer idUtilisateur, LocalDate debut, LocalDate fin) {

        if (debut == null || fin == null || fin.isBefore(debut)) {
            throw new ValidationException("Période invalide.");
        }

        List<Activite> activites =
                activiteRepository.findByUtilisateurEtPeriodeAvecDetails(idUtilisateur, debut, fin);

        BigDecimal total = BigDecimal.ZERO;
        Map<String, BigDecimal> parCategorie = new TreeMap<>();
        Map<LocalDate, BigDecimal> parJour = new LinkedHashMap<>();

        // Tous les jours de la période, même sans activité (utile pour la courbe)
        for (LocalDate jour = debut; !jour.isAfter(fin); jour = jour.plusDays(1)) {
            parJour.put(jour, BigDecimal.ZERO);
        }

        for (Activite a : activites) {
            BigDecimal emission = a.getEmissionsCo2e();
            total = total.add(emission);
            parCategorie.merge(a.getCategorie().getNomCategorie(), emission, BigDecimal::add);
            parJour.merge(a.getDateActivite(), emission, BigDecimal::add);
        }

        long nombreJours = ChronoUnit.DAYS.between(debut, fin) + 1;
        BigDecimal moyenne = total.divide(BigDecimal.valueOf(nombreJours), 4, RoundingMode.HALF_UP);

        String dominante = parCategorie.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("—");

        return new Statistiques(
                total.setScale(4, RoundingMode.HALF_UP),
                moyenne,
                activites.size(),
                dominante,
                parCategorie,
                parJour
        );
    }

    public List<ProgressionObjectif> progressionObjectifs(Integer idUtilisateur) {

        LocalDate aujourdHui = LocalDate.now();
        List<ProgressionObjectif> resultat = new ArrayList<>();

        for (Objectif objectif : objectifRepository.findByUtilisateur(idUtilisateur)) {

            if (objectif.getStatut() == StatutObjectif.ANNULE) {
                continue;
            }

            BigDecimal consomme = activiteRepository.sumEmissionsByUtilisateurEtPeriode(
                    idUtilisateur,
                    objectif.getDateDebut(),
                    objectif.getDateFin()
            );

            double ratio = consomme
                    .divide(objectif.getValeurCible(), 4, RoundingMode.HALF_UP)
                    .doubleValue();

            resultat.add(new ProgressionObjectif(
                    objectif,
                    consomme,
                    ratio,
                    determinerNiveau(objectif, ratio, aujourdHui)
            ));
        }
        return resultat;
    }

    // Règle métier : dépassement > 100 %, alerte dès 80 %, atteint à la fin de la période
    private NiveauAlerte determinerNiveau(Objectif objectif, double ratio, LocalDate aujourdHui) {

        if (ratio > 1.0) {
            return NiveauAlerte.DEPASSE;
        }
        if (objectif.getStatut() == StatutObjectif.ATTEINT || aujourdHui.isAfter(objectif.getDateFin())) {
            return NiveauAlerte.ATTEINT;
        }
        if (ratio >= SEUIL_ALERTE) {
            return NiveauAlerte.ATTENTION;
        }
        return NiveauAlerte.OK;
    }
}