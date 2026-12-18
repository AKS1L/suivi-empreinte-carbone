package ma.emsi.carbone.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import ma.emsi.carbone.model.Objectif;
import ma.emsi.carbone.model.StatutObjectif;
import ma.emsi.carbone.model.Utilisateur;
import ma.emsi.carbone.service.ObjectifService;
import ma.emsi.carbone.service.ValidationException;
import ma.emsi.carbone.session.SessionManager;
import ma.emsi.carbone.util.CrudBoutons;
import ma.emsi.carbone.util.UiUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class ObjectifsController {

    @FXML private TableView<Objectif> table;
    @FXML private TableColumn<Objectif, String> colTitre;
    @FXML private TableColumn<Objectif, String> colCible;
    @FXML private TableColumn<Objectif, String> colDebut;
    @FXML private TableColumn<Objectif, String> colFin;
    @FXML private TableColumn<Objectif, String> colStatut;

    @FXML private VBox panneauFormulaire;
    @FXML private TextField txtTitre;
    @FXML private TextField txtCible;
    @FXML private DatePicker dpDebut;
    @FXML private DatePicker dpFin;
    @FXML private ComboBox<StatutObjectif> cmbStatut;
    @FXML private Button btnAjouter;
    @FXML private Button btnModifier;
    @FXML private Button btnSupprimer;

    private final ObjectifService objectifService = new ObjectifService();
    private final ObservableList<Objectif> donnees = FXCollections.observableArrayList();
    private CrudBoutons<Objectif> crud;

    public void initialize() {
        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitre()));
        colCible.setCellValueFactory(c -> new SimpleStringProperty(UiUtils.kg(c.getValue().getValeurCible())));
        colDebut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateDebut().format(UiUtils.FORMAT_DATE)));
        colFin.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateFin().format(UiUtils.FORMAT_DATE)));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(UiUtils.libelleStatut(c.getValue().getStatut())));

        table.setItems(donnees);

        cmbStatut.getItems().setAll(StatutObjectif.values());
        cmbStatut.setConverter(UiUtils.convertisseur(UiUtils::libelleStatut, ""));

        txtTitre.textProperty().addListener((o, a, b) -> crud.rafraichir());
        txtCible.textProperty().addListener((o, a, b) -> crud.rafraichir());
        dpDebut.valueProperty().addListener((o, a, b) -> crud.rafraichir());
        dpFin.valueProperty().addListener((o, a, b) -> crud.rafraichir());
        cmbStatut.valueProperty().addListener((o, a, b) -> crud.rafraichir());

        crud = new CrudBoutons<>(table, btnAjouter, btnModifier, btnSupprimer,
                this::saisieEnCours, this::formulaireModifie);
        crud.surReinitialisation(this::reinitialiser);
        crud.activerDesselection(table, panneauFormulaire);

        table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> {
            if (b != null) {
                remplirFormulaire(b);
            }
            crud.rafraichir();
        });

        setValeursParDefaut();
        UiUtils.executer(this::charger);
        crud.rafraichir();
    }

    private void charger() {
        donnees.setAll(objectifService.listerObjectifs(SessionManager.getIdUtilisateur()));
    }

    private void setValeursParDefaut() {
        dpDebut.setValue(LocalDate.now());
        dpFin.setValue(LocalDate.now().plusMonths(1));
        cmbStatut.setValue(StatutObjectif.EN_COURS);
    }

    private void reinitialiser() {
        table.getSelectionModel().clearSelection();
        txtTitre.clear();
        txtCible.clear();
        setValeursParDefaut();
        crud.rafraichir();
    }

    private boolean saisieEnCours() {
        return !txtTitre.getText().isBlank() || !txtCible.getText().isBlank();
    }

    private boolean formulaireModifie() {
        Objectif s = table.getSelectionModel().getSelectedItem();
        if (s == null) {
            return false;
        }
        return !txtTitre.getText().trim().equals(s.getTitre())
                || cibleDifferente(s)
                || !Objects.equals(dpDebut.getValue(), s.getDateDebut())
                || !Objects.equals(dpFin.getValue(), s.getDateFin())
                || cmbStatut.getValue() != s.getStatut();
    }

    private boolean cibleDifferente(Objectif s) {
        try {
            BigDecimal c = UiUtils.decimal(txtCible.getText(), "Valeur cible");
            return c == null || c.compareTo(s.getValeurCible()) != 0;
        } catch (RuntimeException e) {
            return true;
        }
    }

    private void remplirFormulaire(Objectif o) {
        txtTitre.setText(o.getTitre());
        txtCible.setText(o.getValeurCible().stripTrailingZeros().toPlainString());
        dpDebut.setValue(o.getDateDebut());
        dpFin.setValue(o.getDateFin());
        cmbStatut.setValue(o.getStatut());
    }

    private Objectif lireFormulaire() {
        Objectif o = new Objectif();
        o.setTitre(txtTitre.getText() == null ? null : txtTitre.getText().trim());
        o.setValeurCible(UiUtils.decimal(txtCible.getText(), "Valeur cible"));
        o.setDateDebut(dpDebut.getValue());
        o.setDateFin(dpFin.getValue());
        o.setStatut(cmbStatut.getValue());

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setIdUtilisateur(SessionManager.getIdUtilisateur());
        o.setUtilisateur(utilisateur);
        return o;
    }

    @FXML
    private void onAjouter() {
        UiUtils.executer(() -> {
            objectifService.ajouterObjectif(lireFormulaire());
            UiUtils.info("Objectif ajouté.");
            charger();
            reinitialiser();
        });
    }

    @FXML
    private void onModifier() {
        Objectif selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            return;
        }
        UiUtils.executer(() -> {
            Objectif o = lireFormulaire();
            o.setIdObjectif(selection.getIdObjectif());
            if (!objectifService.modifierObjectif(o)) {
                throw new ValidationException("Objectif introuvable.");
            }
            UiUtils.info("Objectif modifié.");
            charger();
            reinitialiser();
        });
    }

    @FXML
    private void onSupprimer() {
        Objectif selection = table.getSelectionModel().getSelectedItem();
        if (selection == null || !UiUtils.confirmer("Supprimer cet objectif ?")) {
            return;
        }
        UiUtils.executer(() -> {
            objectifService.supprimerObjectif(selection.getIdObjectif());
            charger();
            reinitialiser();
        });
    }
}