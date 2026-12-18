package ma.emsi.carbone.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** Illustration dessinée du panneau de droite des écrans de connexion et d'inscription. */
public class AuthIllustration extends StackPane {

    private static final Color FOND = Color.web("#F4F4F5");
    private static final Color GRILLE = Color.web("#E7E7EA");
    private static final Color CONTOUR = Color.web("#D4D4D8");
    private static final Color TEXTE_MUTED = Color.web("#737373");
    private static final Color BORDURE = Color.web("#E5E5E5");

    private final Canvas canvas = new Canvas();

    public AuthIllustration() {
        getStyleClass().add("auth-art");
        getChildren().add(canvas);

        widthProperty().addListener((o, a, b) -> dessiner());
        heightProperty().addListener((o, a, b) -> dessiner());
    }

    private void dessiner() {
        double w = getWidth();
        double h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        canvas.setWidth(w);
        canvas.setHeight(h);

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        g.setFill(FOND);
        g.fillRect(0, 0, w, h);

        dessinerGrille(g, w, h);
        dessinerCercles(g, w, h);
        dessinerFeuille(g, w, h);
        dessinerCarte(g, w, h);
    }

    private void dessinerGrille(GraphicsContext g, double w, double h) {
        g.setStroke(GRILLE);
        g.setLineWidth(1);
        for (double x = 0.5; x < w; x += 32) {
            g.strokeLine(x, 0, x, h);
        }
        for (double y = 0.5; y < h; y += 32) {
            g.strokeLine(0, y, w, y);
        }
    }

    private void dessinerCercles(GraphicsContext g, double w, double h) {
        double cx = w / 2;
        double cy = h / 2;
        double r = Math.min(w, h) * 0.42;

        g.setStroke(GRILLE);
        g.setLineWidth(1.2);
        g.strokeOval(cx - r * 1.25, cy - r * 1.25, r * 2.5, r * 2.5);
        g.strokeOval(cx - r * 1.6, cy - r * 1.6, r * 3.2, r * 3.2);
    }

    /** Feuille blanche avec une nervure et un point noir à la pointe. */
    private void dessinerFeuille(GraphicsContext g, double w, double h) {
        double cx = w / 2;
        double cy = h / 2;
        double s = Math.min(w, h) * 0.42;

        g.beginPath();
        g.moveTo(cx - 0.5 * s, cy + 0.5 * s);
        g.bezierCurveTo(cx - 0.5 * s, cy - 0.1 * s, cx - 0.1 * s, cy - 0.5 * s, cx + 0.5 * s, cy - 0.5 * s);
        g.bezierCurveTo(cx + 0.5 * s, cy + 0.1 * s, cx + 0.1 * s, cy + 0.5 * s, cx - 0.5 * s, cy + 0.5 * s);
        g.closePath();

        g.setFill(Color.WHITE);
        g.fill();
        g.setStroke(CONTOUR);
        g.setLineWidth(1.2);
        g.stroke();

        g.setLineWidth(1.5);
        g.strokeLine(cx - 0.45 * s, cy + 0.45 * s, cx + 0.4 * s, cy - 0.4 * s);

        g.setFill(Color.BLACK);
        g.fillOval(cx + 0.5 * s - 6, cy - 0.5 * s - 6, 12, 12);
    }

    /** Petite carte de statistique en haut à droite. */
    private void dessinerCarte(GraphicsContext g, double w, double h) {
        double largeur = Math.min(210, w * 0.6);
        double hauteur = 72;
        double x = w - largeur - 24;
        double y = 24;

        if (x < 16 || y + hauteur > h) {
            return;
        }

        g.setFill(Color.WHITE);
        g.fillRoundRect(x, y, largeur, hauteur, 16, 16);
        g.setStroke(BORDURE);
        g.setLineWidth(1);
        g.strokeRoundRect(x, y, largeur, hauteur, 16, 16);

        g.setFill(TEXTE_MUTED);
        g.setFont(Font.font("System", FontWeight.NORMAL, 11));
        g.fillText("Aujourd'hui", x + 16, y + 26);

        g.setFill(Color.BLACK);
        g.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));
        g.fillText("12,4 kg CO₂e", x + 16, y + 52);

        g.setFill(Color.web("#16A34A"));
        g.fillOval(x + largeur - 24, y + 22, 8, 8);
    }
}