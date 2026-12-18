package ma.emsi.carbone.util;

import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseEvent;

import java.util.function.BooleanSupplier;

public final class CrudBoutons<T> {

    private final TableView<T> table;
    private final Button btnAjouter;
    private final Button btnModifier;
    private final Button btnSupprimer;
    private final BooleanSupplier saisie;
    private final BooleanSupplier modifie;

    private Runnable reinitialiser = () -> { };
    private boolean installe = false;

    public CrudBoutons(TableView<T> table, Button btnAjouter, Button btnModifier, Button btnSupprimer,
                       BooleanSupplier saisie, BooleanSupplier modifie) {
        this.table = table;
        this.btnAjouter = btnAjouter;
        this.btnModifier = btnModifier;
        this.btnSupprimer = btnSupprimer;
        this.saisie = saisie;
        this.modifie = modifie;
    }

    public void surReinitialisation(Runnable action) {
        this.reinitialiser = action;
    }

    /** Met à jour les boutons selon la sélection et l'état du formulaire. */
    public void rafraichir() {
        boolean selection = table.getSelectionModel().getSelectedItem() != null;
        boolean dirty = selection && modifie.getAsBoolean();

        afficher(btnAjouter, !selection);
        btnAjouter.setDisable(!saisie.getAsBoolean());
        afficher(btnModifier, dirty);
        afficher(btnSupprimer, selection && !dirty);
    }

    /** Un clic hors des zones protégées désélectionne l'élément et vide le formulaire. */
    public void activerDesselection(Node... zonesProtegees) {
        Runnable installer = () -> {
            Scene scene = table.getScene();
            if (scene != null && !installe) {
                installe = true;
                EventHandler<MouseEvent> filtre = new EventHandler<>() {
                    @Override
                    public void handle(MouseEvent e) {
                        if (table.getScene() == null) {
                            scene.removeEventFilter(MouseEvent.MOUSE_PRESSED, this);
                            return;
                        }
                        if (!dansZone(e.getTarget(), zonesProtegees)) {
                            reinitialiser.run();
                        }
                    }
                };
                scene.addEventFilter(MouseEvent.MOUSE_PRESSED, filtre);
            }
        };
        installer.run();
        table.sceneProperty().addListener((obs, anc, s) -> installer.run());
    }

    private static void afficher(Node noeud, boolean visible) {
        noeud.setVisible(visible);
        noeud.setManaged(visible);
    }

    private static boolean dansZone(Object cible, Node[] zones) {
        if (!(cible instanceof Node noeud)) {
            return false;
        }
        for (Node zone : zones) {
            for (Node p = noeud; p != null; p = p.getParent()) {
                if (p == zone) {
                    return true;
                }
            }
        }
        return false;
    }
}