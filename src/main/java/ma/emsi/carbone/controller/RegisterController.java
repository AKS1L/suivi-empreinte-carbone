package ma.emsi.carbone.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import ma.emsi.carbone.service.AuthentificationService;
import ma.emsi.carbone.service.ValidationException;
import ma.emsi.carbone.util.Navigator;
import ma.emsi.carbone.util.UiUtils;

public class RegisterController {

    @FXML private TextField txtNom;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtMotDePasse;
    @FXML private PasswordField txtConfirmation;
    @FXML private Label lblErreur;

    private final AuthentificationService auth = new AuthentificationService();

    @FXML
    private void onInscrire() {
        lblErreur.setText("");

        UiUtils.executer(() -> {
            if (!txtMotDePasse.getText().equals(txtConfirmation.getText())) {
                throw new ValidationException("Les mots de passe ne correspondent pas.");
            }

            auth.inscrire(txtNom.getText(), txtEmail.getText(), txtMotDePasse.getText());

            UiUtils.info("Compte créé. Vous pouvez maintenant vous connecter.");
            Navigator.afficherLogin();
        });
    }

    @FXML
    private void onRetour() {
        Navigator.afficherLogin();
    }
}