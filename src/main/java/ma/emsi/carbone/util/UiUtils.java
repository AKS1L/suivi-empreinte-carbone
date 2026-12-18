package ma.emsi.carbone.util;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.StringConverter;
import ma.emsi.carbone.model.StatutObjectif;
import ma.emsi.carbone.service.ValidationException;
import org.kordamp.ikonli.javafx.FontIcon;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

public final class UiUtils {

    public static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final String CSS = Objects.requireNonNull(
            UiUtils.class.getResource("/css/app.css")).toExternalForm();

    private UiUtils() {
    }

    public static String kg(BigDecimal valeur) {
        BigDecimal v = valeur == null ? BigDecimal.ZERO : valeur;
        return String.format(Locale.FRANCE, "%,.2f kg CO₂e", v.doubleValue());
    }

    public static BigDecimal decimal(String texte, String champ) {
        if (texte == null || texte.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(texte.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidationException(champ + " : nombre invalide.");
        }
    }

    public static String libelleStatut(StatutObjectif statut) {
        return switch (statut) {
            case EN_COURS -> "En cours";
            case ATTEINT -> "Atteint";
            case NON_ATTEINT -> "Non atteint";
            case ANNULE -> "Annulé";
        };
    }

    public static <T> StringConverter<T> convertisseur(Function<T, String> libelle, String texteNull) {
        return new StringConverter<>() {
            @Override
            public String toString(T objet) {
                return objet == null ? texteNull : libelle.apply(objet);
            }

            @Override
            public T fromString(String texte) {
                return null;
            }
        };
    }

    public static void executer(Runnable action) {
        try {
            action.run();
        } catch (ValidationException e) {
            erreur(e.getMessage());
        } catch (RuntimeException e) {
            erreur("Erreur inattendue : " + e.getMessage());
        }
    }

    public static void erreur(String message) {
        Alert alert = creerAlerte(Alert.AlertType.ERROR, "Erreur", message,
                "fth-alert-circle", "dialog-icon-danger", ButtonType.OK);
        alert.showAndWait();
    }

    public static void info(String message) {
        Alert alert = creerAlerte(Alert.AlertType.INFORMATION, "Information", message,
                "fth-check-circle", "dialog-icon", ButtonType.OK);
        alert.showAndWait();
    }

    public static boolean confirmer(String message) {
        ButtonType supprimer = new ButtonType("Supprimer", ButtonBar.ButtonData.OK_DONE);
        ButtonType annuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alert = creerAlerte(Alert.AlertType.CONFIRMATION, "Confirmation", message,
                "fth-alert-triangle", "dialog-icon-danger", supprimer, annuler);
        boutonStyle(alert, supprimer, "danger");

        return alert.showAndWait().filter(supprimer::equals).isPresent();
    }

    private static Alert creerAlerte(Alert.AlertType type, String titre, String message,
                                     String icone, String classeIcone, ButtonType... boutons) {
        Alert alert = new Alert(type, message, boutons);
        alert.initStyle(StageStyle.UNDECORATED);
        alert.setTitle(titre);
        alert.setHeaderText(null);

        DialogPane pane = alert.getDialogPane();
        pane.getStylesheets().add(CSS);
        pane.getStyleClass().add("app-dialog");
        pane.setHeader(entete(alert, titre, icone, classeIcone));

        rendreDeplacable(pane);
        return alert;
    }

    /** En-tête personnalisé : icône, titre et bouton × qui annule. */
    private static HBox entete(Alert alert, String titre, String icone, String classeIcone) {
        FontIcon icon = new FontIcon(icone);
        icon.setIconSize(16);
        icon.getStyleClass().add(classeIcone);

        Label lbl = new Label(titre);
        lbl.getStyleClass().add("dialog-title");

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        Button fermer = new Button();
        fermer.setGraphic(new FontIcon("fth-x"));
        fermer.getStyleClass().addAll("flat", "dialog-close");
        fermer.setOnAction(e -> annulerEtFermer(alert));

        HBox box = new HBox(10, icon, lbl, espace, fermer);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().add("dialog-header");
        return box;
    }

    /** Ferme la boîte avec le bouton d'annulation si elle en a un, sinon avec le résultat par défaut. */
    private static void annulerEtFermer(Alert alert) {
        ButtonType annulation = alert.getButtonTypes().stream()
                .filter(b -> b.getButtonData().isCancelButton())
                .findFirst()
                .orElse(ButtonType.CLOSE);
        alert.setResult(annulation);
        alert.close();
    }

    /** Déplace la fenêtre en faisant glisser la boîte de dialogue. */
    private static void rendreDeplacable(DialogPane pane) {
        double[] decalage = new double[2];

        pane.setOnMousePressed(e -> {
            Window w = pane.getScene().getWindow();
            decalage[0] = e.getScreenX() - w.getX();
            decalage[1] = e.getScreenY() - w.getY();
        });

        pane.setOnMouseDragged(e -> {
            Window w = pane.getScene().getWindow();
            w.setX(e.getScreenX() - decalage[0]);
            w.setY(e.getScreenY() - decalage[1]);
        });
    }

    private static void boutonStyle(Alert alert, ButtonType bouton, String classe) {
        alert.setOnShown(e -> {
            javafx.scene.Node n = alert.getDialogPane().lookupButton(bouton);
            if (n instanceof Button) {
                n.getStyleClass().add(classe);
            }
        });
    }
}