package ma.emsi.carbone.controller;

import atlantafx.base.controls.CustomTextField;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import ma.emsi.carbone.model.Activite;
import ma.emsi.carbone.model.Categorie;
import ma.emsi.carbone.model.FacteurEmission;
import ma.emsi.carbone.model.Utilisateur;
import ma.emsi.carbone.service.ActiviteService;
import ma.emsi.carbone.service.CalculateurEmission;
import ma.emsi.carbone.service.ReferentielService;
import ma.emsi.carbone.service.ValidationException;
import ma.emsi.carbone.session.SessionManager;
import ma.emsi.carbone.util.CrudBoutons;
import ma.emsi.carbone.util.CsvExporter;
import ma.emsi.carbone.util.UiUtils;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class ActivitesController {

    @FXML private CustomTextField txtRecherche;
    @FXML private ComboBox<Categorie> cmbCategorieFiltre;
    @FXML private DatePicker dpDebutFiltre;
    @FXML private DatePicker dpFinFiltre;

    @FXML private TableView<Activite> table;
    @FXML private TableColumn<Activite, String> colDate;
    @FXML private TableColumn<Activite, String> colDescription;
    @FXML private TableColumn<Activite, String> colCategorie;
    @FXML private TableColumn<Activite, String> colQuantite;
    @FXML private TableColumn<Activite, String> colEmissions;
    @FXML private Label lblCompteur;

    @FXML private VBox panneauFormulaire;
    @FXML private TextField txtDescription;
    @FXML private TextField txtQuantite;
    @FXML private Label lblUnite;
    @FXML private Label lblEstimation;
    @FXML private ComboBox<Categorie> cmbCategorie;
    @FXML private ComboBox<FacteurEmission> cmbFacteur;
    @FXML private DatePicker dpFormDate;
    @FXML private Button btnAjouter;
    @FXML private Button btnModifier;
    @FXML private Button btnSupprimer;

    private final ActiviteService activiteService = new ActiviteService();
    private final ReferentielService referentielService = new ReferentielService();
    private final CalculateurEmission calculateur = new CalculateurEmission();

    private final ObservableList<Activite> donnees = FXCollections.observableArrayList();
    private final FilteredList<Activite> filtrees = new FilteredList<>(donnees, a -> true);

    private CrudBoutons<Activite> crud;

    public void initialize() {
        colDate.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDateActivite().format(UiUtils.FORMAT_DATE)));
        colDescription.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDescription()));
        colCategorie.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCategorie().getNomCategorie()));
        colQuantite.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getQuantite().stripTrailingZeros().toPlainString()
                        + " " + c.getValue().getUnite()));
        colEmissions.setCellValueFactory(c ->
                new SimpleStringProperty(UiUtils.kg(c.getValue().getEmissionsCo2e())));

        SortedList<Activite> triees = new SortedList<>(filtrees);
        triees.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(triees);

        txtRecherche.textProperty().addListener((o, a, b) -> appliquerFiltres());
        cmbCategorieFiltre.valueProperty().addListener((o, a, b) -> appliquerFiltres());
        dpDebutFiltre.valueProperty().addListener((o, a, b) -> appliquerFiltres());
        dpFinFiltre.valueProperty().addListener((o, a, b) -> appliquerFiltres());

        cmbCategorie.setConverter(UiUtils.convertisseur(Categorie::getNomCategorie, ""));
        cmbCategorieFiltre.setConverter(UiUtils.convertisseur(Categorie::getNomCategorie, "Toutes les catégories"));
        cmbFacteur.setConverter(UiUtils.convertisseur(
                f -> f.getNomFacteur() + " (" + f.getUnite() + ")", ""));

        cmbCategorie.valueProperty().addListener((o, ancienne, categorie) -> {
            cmbFacteur.getItems().clear();
            if (categorie != null) {
                cmbFacteur.getItems().setAll(referentielService.facteursDeCategorie(categorie.getIdCategorie()));
            }
            mettreAJourEstimation();
            crud.rafraichir();
        });
        cmbFacteur.valueProperty().addListener((o, ancien, facteur) -> {
            lblUnite.setText(facteur == null ? "—" : facteur.getUnite());
            mettreAJourEstimation();
            crud.rafraichir();
        });
        txtQuantite.textProperty().addListener((o, a, b) -> {
            mettreAJourEstimation();
            crud.rafraichir();
        });
        txtDescription.textProperty().addListener((o, a, b) -> crud.rafraichir());
        dpFormDate.valueProperty().addListener((o, a, b) -> crud.rafraichir());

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

        dpFormDate.setValue(LocalDate.now());

        UiUtils.executer(() -> {
            chargerReferentiel();
            chargerDonnees();
        });
        crud.rafraichir();
    }

    private void chargerReferentiel() {
        List<Categorie> categories = referentielService.listerCategories();

        cmbCategorie.getItems().setAll(categories);

        cmbCategorieFiltre.getItems().clear();
        cmbCategorieFiltre.getItems().add(null);
        cmbCategorieFiltre.getItems().addAll(categories);
        cmbCategorieFiltre.getSelectionModel().selectFirst();
    }

    private void chargerDonnees() {
        donnees.setAll(activiteService.listerActivites(SessionManager.getIdUtilisateur()));
        appliquerFiltres();
    }

    private void appliquerFiltres() {
        String recherche = txtRecherche.getText() == null
                ? "" : txtRecherche.getText().trim().toLowerCase(Locale.ROOT);
        Categorie categorie = cmbCategorieFiltre.getValue();
        LocalDate debut = dpDebutFiltre.getValue();
        LocalDate fin = dpFinFiltre.getValue();

        filtrees.setPredicate(a ->
                (recherche.isEmpty()
                        || a.getDescription().toLowerCase(Locale.ROOT).contains(recherche)
                        || a.getCategorie().getNomCategorie().toLowerCase(Locale.ROOT).contains(recherche))
                        && (categorie == null
                        || categorie.getIdCategorie().equals(a.getCategorie().getIdCategorie()))
                        && (debut == null || !a.getDateActivite().isBefore(debut))
                        && (fin == null || !a.getDateActivite().isAfter(fin))
        );

        BigDecimal total = filtrees.stream()
                .map(Activite::getEmissionsCo2e)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        lblCompteur.setText(filtrees.size() + " activité(s) — total " + UiUtils.kg(total));
    }

    private void remplirFormulaire(Activite a) {
        txtDescription.setText(a.getDescription());
        txtQuantite.setText(a.getQuantite().stripTrailingZeros().toPlainString());
        dpFormDate.setValue(a.getDateActivite());

        cmbCategorie.getItems().stream()
                .filter(c -> c.getIdCategorie().equals(a.getCategorie().getIdCategorie()))
                .findFirst()
                .ifPresent(c -> cmbCategorie.getSelectionModel().select(c));

        Integer idFacteur = a.getFacteurEmission().getIdFacteur();
        cmbFacteur.getItems().stream()
                .filter(f -> f.getIdFacteur().equals(idFacteur))
                .findFirst()
                .ifPresent(f -> cmbFacteur.getSelectionModel().select(f));
    }

    /** Vide le formulaire et désélectionne la ligne. */
    private void reinitialiser() {
        table.getSelectionModel().clearSelection();
        txtDescription.clear();
        txtQuantite.clear();
        cmbCategorie.getSelectionModel().clearSelection();
        cmbFacteur.getItems().clear();
        lblUnite.setText("—");
        lblEstimation.setText("—");
        dpFormDate.setValue(LocalDate.now());
        crud.rafraichir();
    }

    /** Vrai si l'utilisateur a saisi quelque chose (la date par défaut ne compte pas). */
    private boolean saisieEnCours() {
        return !txtDescription.getText().isBlank()
                || !txtQuantite.getText().isBlank()
                || cmbCategorie.getValue() != null
                || cmbFacteur.getValue() != null;
    }

    /** Vrai si un élément est sélectionné et que le formulaire diffère de cet élément. */
    private boolean formulaireModifie() {
        Activite s = table.getSelectionModel().getSelectedItem();
        if (s == null) {
            return false;
        }
        return !txtDescription.getText().trim().equals(s.getDescription())
                || quantiteDifferente(s)
                || cmbCategorie.getValue() == null
                || !cmbCategorie.getValue().getIdCategorie().equals(s.getCategorie().getIdCategorie())
                || cmbFacteur.getValue() == null
                || !cmbFacteur.getValue().getIdFacteur().equals(s.getFacteurEmission().getIdFacteur())
                || !Objects.equals(dpFormDate.getValue(), s.getDateActivite());
    }

    private boolean quantiteDifferente(Activite s) {
        try {
            BigDecimal q = UiUtils.decimal(txtQuantite.getText(), "Quantité");
            return q == null || q.compareTo(s.getQuantite()) != 0;
        } catch (RuntimeException e) {
            return true;
        }
    }

    private Activite lireFormulaire() {
        Categorie categorie = cmbCategorie.getValue();
        FacteurEmission facteur = cmbFacteur.getValue();

        if (categorie == null) {
            throw new ValidationException("Choisissez une catégorie.");
        }
        if (facteur == null) {
            throw new ValidationException("Choisissez un facteur d'émission.");
        }

        Activite a = new Activite();
        a.setDescription(txtDescription.getText() == null ? null : txtDescription.getText().trim());
        a.setQuantite(UiUtils.decimal(txtQuantite.getText(), "Quantité"));
        a.setUnite(facteur.getUnite());
        a.setDateActivite(dpFormDate.getValue());

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setIdUtilisateur(SessionManager.getIdUtilisateur());
        a.setUtilisateur(utilisateur);

        Categorie cat = new Categorie();
        cat.setIdCategorie(categorie.getIdCategorie());
        a.setCategorie(cat);

        FacteurEmission ref = new FacteurEmission();
        ref.setIdFacteur(facteur.getIdFacteur());
        a.setFacteurEmission(ref);

        return a;
    }

    private void mettreAJourEstimation() {
        try {
            BigDecimal quantite = UiUtils.decimal(txtQuantite.getText(), "Quantité");
            FacteurEmission facteur = cmbFacteur.getValue();
            lblEstimation.setText(quantite == null || facteur == null
                    ? "—"
                    : UiUtils.kg(calculateur.calculer(quantite, facteur.getValeur())));
        } catch (RuntimeException e) {
            lblEstimation.setText("—");
        }
    }

    @FXML
    private void onAjouter() {
        UiUtils.executer(() -> {
            activiteService.ajouterActivite(lireFormulaire());
            UiUtils.info("Activité ajoutée.");
            chargerDonnees();
            reinitialiser();
        });
    }

    @FXML
    private void onModifier() {
        Activite selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            return;
        }
        UiUtils.executer(() -> {
            Activite a = lireFormulaire();
            a.setIdActivite(selection.getIdActivite());
            if (!activiteService.modifierActivite(a)) {
                throw new ValidationException("Activité introuvable.");
            }
            UiUtils.info("Activité modifiée.");
            chargerDonnees();
            reinitialiser();
        });
    }

    @FXML
    private void onSupprimer() {
        Activite selection = table.getSelectionModel().getSelectedItem();
        if (selection == null || !UiUtils.confirmer("Supprimer cette activité ?")) {
            return;
        }
        UiUtils.executer(() -> {
            activiteService.supprimerActivite(selection.getIdActivite());
            chargerDonnees();
            reinitialiser();
        });
    }

    @FXML
    private void onExporter() {
        UiUtils.executer(() -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Exporter les activités");
            chooser.setInitialFileName("activites.csv");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier CSV", "*.csv"));

            File fichier = chooser.showSaveDialog(table.getScene().getWindow());
            if (fichier != null) {
                CsvExporter.exporterActivites(fichier, new ArrayList<>(filtrees));
                UiUtils.info("Export terminé : " + fichier.getName());
            }
        });
    }
}