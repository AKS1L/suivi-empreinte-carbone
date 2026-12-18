package ma.emsi.carbone.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import ma.emsi.carbone.model.Categorie;
import ma.emsi.carbone.model.FacteurEmission;
import ma.emsi.carbone.service.ReferentielService;
import ma.emsi.carbone.service.ValidationException;
import ma.emsi.carbone.util.Async;
import ma.emsi.carbone.util.CrudBoutons;
import ma.emsi.carbone.util.UiUtils;


import java.math.BigDecimal;
import java.util.List;

public class ReferentielController {

    @FXML private TableView<FacteurEmission> table;
    @FXML private TableColumn<FacteurEmission, String> colNom;
    @FXML private TableColumn<FacteurEmission, String> colCategorie;
    @FXML private TableColumn<FacteurEmission, String> colUnite;
    @FXML private TableColumn<FacteurEmission, String> colValeur;
    @FXML private TableColumn<FacteurEmission, String> colSource;

    @FXML private javafx.scene.layout.VBox panneauFormulaire;
    @FXML private TextField txtNom;
    @FXML private ComboBox<Categorie> cmbCategorie;
    @FXML private Button btnNouvelleCategorie;
    @FXML private TextField txtNouvelleCategorie;
    @FXML private Button btnValiderCategorie;
    @FXML private TextField txtUnite;
    @FXML private TextField txtValeur;
    @FXML private TextField txtSource;
    @FXML private Button btnAjouter;
    @FXML private Button btnModifier;
    @FXML private Button btnSupprimer;
    @FXML private Button btnAnnulerCategorie;

    private final ReferentielService service = new ReferentielService();
    private final ObservableList<FacteurEmission> donnees = FXCollections.observableArrayList();
    private CrudBoutons<FacteurEmission> crud;

    /** Résultat de l'ajout : la catégorie créée et la liste mise à jour. */
    private record Resultat(Categorie nouvelle, List<Categorie> categories) {
    }

    public void initialize() {
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomFacteur()));
        colCategorie.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategorie().getNomCategorie()));
        colUnite.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUnite()));
        colValeur.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getValeur().stripTrailingZeros().toPlainString()));
        colSource.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSource() == null ? "—" : c.getValue().getSource()));

        table.setItems(donnees);
        cmbCategorie.setConverter(UiUtils.convertisseur(Categorie::getNomCategorie, ""));

        // Échap annule la saisie d'une nouvelle catégorie
        txtNouvelleCategorie.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                basculerCategorie(false);
            }
        });

        txtNom.textProperty().addListener((o, a, b) -> crud.rafraichir());
        txtUnite.textProperty().addListener((o, a, b) -> crud.rafraichir());
        txtValeur.textProperty().addListener((o, a, b) -> crud.rafraichir());
        txtSource.textProperty().addListener((o, a, b) -> crud.rafraichir());
        cmbCategorie.valueProperty().addListener((o, a, b) -> crud.rafraichir());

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

        basculerCategorie(false);

        Async.executer(
                () -> {
                    List<Categorie> categories = service.listerCategories();
                    List<FacteurEmission> facteurs = service.listerFacteurs();
                    return new Donnees(categories, facteurs);
                },
                d -> {
                    cmbCategorie.getItems().setAll(d.categories());
                    donnees.setAll(d.facteurs());
                },
                erreur -> UiUtils.erreur(erreur.getMessage())
        );
        crud.rafraichir();
    }

    private record Donnees(List<Categorie> categories, List<FacteurEmission> facteurs) {
    }

    private void charger() {
        Async.executer(
                service::listerFacteurs,
                donnees::setAll,
                erreur -> UiUtils.erreur(erreur.getMessage())
        );
    }

    /** Bascule entre la liste déroulante et le champ de saisie de nouvelle catégorie. */
    private void basculerCategorie(boolean saisie) {
        cmbCategorie.setVisible(!saisie);
        cmbCategorie.setManaged(!saisie);
        btnAnnulerCategorie.setVisible(saisie);
        btnAnnulerCategorie.setManaged(saisie);
        btnNouvelleCategorie.setVisible(!saisie);
        btnNouvelleCategorie.setManaged(!saisie);

        txtNouvelleCategorie.setVisible(saisie);
        txtNouvelleCategorie.setManaged(saisie);
        btnValiderCategorie.setVisible(saisie);
        btnValiderCategorie.setManaged(saisie);

        txtNouvelleCategorie.clear();
        if (saisie) {
            txtNouvelleCategorie.requestFocus();
        }
    }

    @FXML
    private void onNouvelleCategorie() {
        basculerCategorie(true);
    }

    @FXML
    private void onAnnulerCategorie() {
        basculerCategorie(false);
    }

    @FXML
    private void onValiderCategorie() {
        String nom = txtNouvelleCategorie.getText() == null ? "" : txtNouvelleCategorie.getText().trim();

        Async.executer(
                () -> {
                    Categorie nouvelle = service.ajouterCategorie(nom);
                    return new Resultat(nouvelle, service.listerCategories());
                },
                r -> {
                    cmbCategorie.getItems().setAll(r.categories());
                    cmbCategorie.getItems().stream()
                            .filter(c -> c.getIdCategorie().equals(r.nouvelle().getIdCategorie()))
                            .findFirst()
                            .ifPresent(c -> cmbCategorie.getSelectionModel().select(c));
                    basculerCategorie(false);
                },
                erreur -> UiUtils.erreur(erreur.getMessage())
        );
    }

    private void reinitialiser() {
        table.getSelectionModel().clearSelection();
        txtNom.clear();
        txtUnite.clear();
        txtValeur.clear();
        txtSource.clear();
        cmbCategorie.getSelectionModel().clearSelection();
        basculerCategorie(false);
        crud.rafraichir();
    }

    private boolean saisieEnCours() {
        return !txtNom.getText().isBlank()
                || !txtUnite.getText().isBlank()
                || !txtValeur.getText().isBlank()
                || !txtSource.getText().isBlank()
                || cmbCategorie.getValue() != null;
    }

    private boolean formulaireModifie() {
        FacteurEmission s = table.getSelectionModel().getSelectedItem();
        if (s == null) {
            return false;
        }
        Categorie cat = cmbCategorie.getValue();
        return !txtNom.getText().trim().equals(s.getNomFacteur())
                || !txtUnite.getText().trim().equals(s.getUnite())
                || valeurDifferente(s)
                || !txtSource.getText().trim().equals(s.getSource() == null ? "" : s.getSource())
                || cat == null
                || !cat.getIdCategorie().equals(s.getCategorie().getIdCategorie());
    }

    private boolean valeurDifferente(FacteurEmission s) {
        try {
            BigDecimal v = UiUtils.decimal(txtValeur.getText(), "Valeur");
            return v == null || v.compareTo(s.getValeur()) != 0;
        } catch (RuntimeException e) {
            return true;
        }
    }

    private void remplirFormulaire(FacteurEmission f) {
        txtNom.setText(f.getNomFacteur());
        txtUnite.setText(f.getUnite());
        txtValeur.setText(f.getValeur().stripTrailingZeros().toPlainString());
        txtSource.setText(f.getSource());
        cmbCategorie.getItems().stream()
                .filter(c -> c.getIdCategorie().equals(f.getCategorie().getIdCategorie()))
                .findFirst()
                .ifPresent(c -> cmbCategorie.getSelectionModel().select(c));
    }

    private FacteurEmission lireFormulaire() {
        FacteurEmission f = new FacteurEmission();
        f.setNomFacteur(txtNom.getText() == null ? null : txtNom.getText().trim());
        f.setUnite(txtUnite.getText() == null ? null : txtUnite.getText().trim());
        f.setValeur(UiUtils.decimal(txtValeur.getText(), "Valeur"));
        f.setSource(txtSource.getText() == null || txtSource.getText().isBlank()
                ? null : txtSource.getText().trim());
        return f;
    }

    @FXML
    private void onAjouter() {
        Categorie categorie = cmbCategorie.getValue();
        if (categorie == null) {
            UiUtils.erreur("Choisissez une catégorie.");
            return;
        }
        UiUtils.executer(() -> {
            service.ajouterFacteur(lireFormulaire(), categorie.getIdCategorie());
            UiUtils.info("Facteur ajouté.");
            charger();
            reinitialiser();
        });
    }

    @FXML
    private void onModifier() {
        FacteurEmission selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            return;
        }
        UiUtils.executer(() -> {
            FacteurEmission f = lireFormulaire();
            f.setIdFacteur(selection.getIdFacteur());
            Categorie categorie = cmbCategorie.getValue();
            if (!service.modifierFacteur(f, categorie == null ? null : categorie.getIdCategorie())) {
                throw new ValidationException("Facteur introuvable.");
            }
            UiUtils.info("Facteur modifié.");
            charger();
            reinitialiser();
        });
    }

    @FXML
    private void onSupprimer() {
        FacteurEmission selection = table.getSelectionModel().getSelectedItem();
        if (selection == null || !UiUtils.confirmer("Supprimer ce facteur d'émission ?")) {
            return;
        }
        UiUtils.executer(() -> {
            service.supprimerFacteur(selection.getIdFacteur());
            charger();
            reinitialiser();
        });
    }
}