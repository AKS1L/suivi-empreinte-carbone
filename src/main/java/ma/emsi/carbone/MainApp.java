package ma.emsi.carbone;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        Label title = new Label("Suivi d'empreinte carbone");

        StackPane root = new StackPane(title);

        Scene scene = new Scene(root, 1000, 650);

        stage.setTitle("Suivi d'empreinte carbone");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(550);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
