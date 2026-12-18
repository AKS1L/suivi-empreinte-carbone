package ma.emsi.carbone.controller;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import ma.emsi.carbone.service.TableauDeBordService;
import ma.emsi.carbone.service.TableauDeBordService.NiveauAlerte;
import ma.emsi.carbone.service.TableauDeBordService.ProgressionObjectif;
import ma.emsi.carbone.service.TableauDeBordService.Statistiques;
import ma.emsi.carbone.session.SessionManager;
import ma.emsi.carbone.util.Async;
import ma.emsi.carbone.util.UiUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardController {

    private static final DateTimeFormatter FORMAT_JOUR = DateTimeFormatter.ofPattern("dd/MM");

    @FXML private ComboBox<String> cmbPeriode;
    @FXML private Label lblTotal;
    @FXML private Label lblMoyenne;
    @FXML private Label lblNombre;
    @FXML private Label lblDominante;
    @FXML private PieChart pieCategories;
    @FXML private LineChart<String, Number> lineJournalier;
    @FXML private Label lblAucunObjectif;
    @FXML private VBox vboxObjectifs;

    private final TableauDeBordService service = new TableauDeBordService();

    public void initialize() {
        cmbPeriode.getItems().setAll("7 derniers jours", "30 derniers jours", "Année en cours");
        cmbPeriode.getSelectionModel().selectFirst();
        cmbPeriode.valueProperty().addListener((o, a, b) -> actualiser());
        actualiser();
    }

    @FXML
    private void onActualiser() {
        actualiser();
    }

    private record Donnees(Statistiques stats, List<ProgressionObjectif> progressions) {
    }

    private void actualiser() {
        LocalDate fin = LocalDate.now();
        LocalDate debut = switch (cmbPeriode.getValue()) {
            case "30 derniers jours" -> fin.minusDays(29);
            case "Année en cours" -> LocalDate.of(fin.getYear(), 1, 1);
            default -> fin.minusDays(6);
        };
        Integer idUtilisateur = SessionManager.getIdUtilisateur();

        // Calcul en arrière-plan, mise à jour de l'interface sur le thread JavaFX
        Async.executer(
                () -> new Donnees(
                        service.statistiques(idUtilisateur, debut, fin),
                        service.progressionObjectifs(idUtilisateur)
                ),
                d -> {
                    afficherIndicateurs(d.stats());
                    afficherGraphiques(d.stats());
                    afficherObjectifs(d.progressions());
                },
                erreur -> UiUtils.erreur(erreur.getMessage())
        );
    }

    private void afficherIndicateurs(Statistiques stats) {
        lblTotal.setText(UiUtils.kg(stats.total()));
        lblMoyenne.setText(UiUtils.kg(stats.moyenneJournaliere()) + " / jour");
        lblNombre.setText(String.valueOf(stats.nombreActivites()));
        lblDominante.setText(stats.categorieDominante());
    }

    private void afficherGraphiques(Statistiques stats) {
        pieCategories.getData().setAll(
                stats.parCategorie().entrySet().stream()
                        .map(e -> new PieChart.Data(e.getKey(), e.getValue().doubleValue()))
                        .toList()
        );

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        stats.parJour().forEach((jour, valeur) ->
                serie.getData().add(new XYChart.Data<>(jour.format(FORMAT_JOUR), valeur.doubleValue()))
        );
        lineJournalier.getData().setAll(serie);
    }

    private void afficherObjectifs(List<ProgressionObjectif> progressions) {
        vboxObjectifs.getChildren().clear();

        boolean vide = progressions.isEmpty();
        lblAucunObjectif.setVisible(vide);
        lblAucunObjectif.setManaged(vide);

        for (int i = 0; i < progressions.size(); i++) {
            ProgressionObjectif p = progressions.get(i);

            Label titre = new Label(p.objectif().getTitre());
            titre.getStyleClass().add("text-bold");

            ProgressBar barre = new ProgressBar(Math.min(p.ratio(), 1.0));
            barre.setMaxWidth(Double.MAX_VALUE);
            barre.getStyleClass().add(classeBarre(p.niveau()));

            Label detail = new Label(
                    UiUtils.kg(p.consomme()) + " / " + UiUtils.kg(p.objectif().getValeurCible())
                            + "  —  " + Math.round(p.ratio() * 100) + " %"
            );
            detail.getStyleClass().add("text-muted");

            Label alerte = new Label(p.niveau().getLibelle());
            alerte.getStyleClass().add(classeTexte(p.niveau()));

            vboxObjectifs.getChildren().add(new VBox(6, titre, barre, detail, alerte));

            if (i < progressions.size() - 1) {
                vboxObjectifs.getChildren().add(new Separator());
            }
        }
    }

    private String classeBarre(NiveauAlerte niveau) {
        return switch (niveau) {
            case OK, ATTEINT -> "progress-ok";
            case ATTENTION -> "progress-warn";
            case DEPASSE -> "progress-danger";
        };
    }

    private String classeTexte(NiveauAlerte niveau) {
        return switch (niveau) {
            case OK, ATTEINT -> "text-ok";
            case ATTENTION -> "text-warn";
            case DEPASSE -> "text-danger";
        };
    }
}