package ma.emsi.carbone.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import ma.emsi.carbone.model.Rapport;
import ma.emsi.carbone.service.RapportService;
import ma.emsi.carbone.session.SessionManager;
import ma.emsi.carbone.util.UiUtils;

import java.time.LocalDate;

public class RapportsController {

    @FXML private DatePicker dpDebut;
    @FXML private DatePicker dpFin;
    @FXML private TableView<Rapport> table;
    @FXML private TableColumn<Rapport, String> colPeriode;
    @FXML private TableColumn<Rapport, String> colTotal;
    @FXML private TableColumn<Rapport, String> colDate;

    private final RapportService rapportService = new RapportService();
    private final ObservableList<Rapport> donnees = FXCollections.observableArrayList();

    public void initialize() {
        colPeriode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPeriode()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(UiUtils.kg(c.getValue().getTotalEmissions())));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateGeneration().format(UiUtils.FORMAT_DATE_HEURE)));

        table.setItems(donnees);

        dpDebut.setValue(LocalDate.now().withDayOfMonth(1));
        dpFin.setValue(LocalDate.now());

        UiUtils.executer(this::charger);
    }

    private void charger() {
        donnees.setAll(rapportService.listerRapports(SessionManager.getIdUtilisateur()));
    }

    @FXML
    private void onGenerer() {
        UiUtils.executer(() -> {
            rapportService.genererRapport(
                    SessionManager.getIdUtilisateur(),
                    dpDebut.getValue(),
                    dpFin.getValue()
            );
            UiUtils.info("Rapport généré.");
            charger();
        });
    }
}