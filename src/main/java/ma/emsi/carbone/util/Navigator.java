package ma.emsi.carbone.util;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public final class Navigator {

    private static Stage stage;
    private static StackPane zoneContenu;

    private Navigator() {
    }

    public static void init(Stage s) {
        stage = s;
    }

    public static void afficherLogin() {
        appliquer("login.fxml", 980, 640, "Connexion");
    }

    public static void afficherRegister() {
        appliquer("register.fxml", 980, 680, "Inscription");
    }

    public static void afficherShell() {
        appliquer("shell.fxml", 1280, 800, "Suivi d'empreinte carbone");
    }

    public static void enregistrerZoneContenu(StackPane zone) {
        zoneContenu = zone;
    }

    public static void afficherVue(String fxml) {
        Objects.requireNonNull(zoneContenu, "Zone de contenu non initialisée.");
        zoneContenu.getChildren().setAll(charger(fxml));
    }

    /**
     * Change de scène en conservant l'état maximisé de la fenêtre.
     * Si la fenêtre n'est pas maximisée, sa taille est adaptée à l'écran.
     */
    private static void appliquer(String fxml, double largeur, double hauteur, String titre) {
        boolean maximisee = stage.isMaximized();

        Scene scene = new Scene(charger(fxml));
        scene.getStylesheets().add(
                Objects.requireNonNull(Navigator.class.getResource("/css/app.css")).toExternalForm()
        );

        stage.setTitle(titre);
        stage.setScene(scene);

        if (maximisee) {
            stage.setMaximized(true);
        } else {
            dimensionner(largeur, hauteur);
            stage.centerOnScreen();
        }
    }

    /** Adapte la taille à l'écran : jamais plus grande que la zone visible (barre des tâches exclue). */
    private static void dimensionner(double largeur, double hauteur) {
        Rectangle2D zone = Screen.getPrimary().getVisualBounds();
        stage.setWidth(Math.min(largeur, zone.getWidth() * 0.95));
        stage.setHeight(Math.min(hauteur, zone.getHeight() * 0.92));
    }

    private static Parent charger(String fxml) {
        try {
            return FXMLLoader.load(
                    Objects.requireNonNull(Navigator.class.getResource("/fxml/" + fxml))
            );
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de charger la vue " + fxml, e);
        }
    }
}