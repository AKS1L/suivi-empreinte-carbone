package ma.emsi.carbone.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import ma.emsi.carbone.model.Utilisateur;
import ma.emsi.carbone.session.SessionManager;
import ma.emsi.carbone.util.Navigator;

import java.util.List;

public class ShellController {

    @FXML private StackPane zoneContenu;
    @FXML private Label lblNom;
    @FXML private Label lblRole;
    @FXML private ToggleButton btnDashboard;
    @FXML private ToggleButton btnActivites;
    @FXML private ToggleButton btnObjectifs;
    @FXML private ToggleButton btnRapports;
    @FXML private ToggleButton btnReferentiel;

    public void initialize() {
        Utilisateur utilisateur = SessionManager.getUtilisateur();
        boolean admin = SessionManager.estAdmin();

        lblNom.setText(utilisateur.getNom());
        lblRole.setText(admin ? "Administrateur" : "Utilisateur");

        // Contrôle d'accès par rôle : menu réservé à l'ADMIN
        btnReferentiel.setVisible(admin);
        btnReferentiel.setManaged(admin);

        ToggleGroup groupe = new ToggleGroup();
        groupe.getToggles().addAll(btnDashboard, btnActivites, btnObjectifs, btnRapports);
        if (admin) {
            groupe.getToggles().add(btnReferentiel);
        }

        List.of(btnDashboard, btnActivites, btnObjectifs, btnRapports, btnReferentiel)
                .forEach(b -> b.setMaxWidth(Double.MAX_VALUE));

        Navigator.enregistrerZoneContenu(zoneContenu);
        btnDashboard.setSelected(true);
        Navigator.afficherVue("dashboard.fxml");
    }

    @FXML private void onDashboard() { Navigator.afficherVue("dashboard.fxml"); }

    @FXML private void onActivites() { Navigator.afficherVue("activites.fxml"); }

    @FXML private void onObjectifs() { Navigator.afficherVue("objectifs.fxml"); }

    @FXML private void onRapports() { Navigator.afficherVue("rapports.fxml"); }

    @FXML private void onReferentiel() {
        if (SessionManager.estAdmin()) {
            Navigator.afficherVue("referentiel.fxml");
        }
    }

    @FXML
    private void onDeconnexion() {
        SessionManager.fermer();
        Navigator.afficherLogin();
    }
}