package ma.emsi.carbone.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import ma.emsi.carbone.model.Utilisateur;
import ma.emsi.carbone.service.AuthentificationService;
import ma.emsi.carbone.session.SessionManager;
import ma.emsi.carbone.util.Async;
import ma.emsi.carbone.util.Navigator;
import ma.emsi.carbone.util.UiUtils;

import java.util.Optional;

public class LoginController {

    @FXML private TextField txtEmail;
    @FXML private PasswordField txtMotDePasse;
    @FXML private Label lblErreur;
    @FXML private Button btnConnexion;

    private final AuthentificationService auth = new AuthentificationService();

    @FXML
    private void onConnexion() {
        lblErreur.setText("");
        String email = txtEmail.getText();
        String motDePasse = txtMotDePasse.getText();

        btnConnexion.setDisable(true);
        btnConnexion.setText("Connexion...");

        Async.executer(
                () -> auth.connecter(email, motDePasse),
                (Optional<Utilisateur> resultat) -> {
                    reactiver();
                    if (resultat.isEmpty()) {
                        lblErreur.setText("Email ou mot de passe incorrect.");
                        return;
                    }
                    SessionManager.ouvrir(resultat.get());
                    txtMotDePasse.clear();
                    Navigator.afficherShell();
                },
                erreur -> {
                    reactiver();
                    UiUtils.erreur(erreur.getMessage());
                }
        );
    }

    private void reactiver() {
        btnConnexion.setDisable(false);
        btnConnexion.setText("Se connecter");
    }

    @FXML
    private void onInscription() {
        Navigator.afficherRegister();
    }
}