package ma.emsi.carbone;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.stage.Stage;
import ma.emsi.carbone.config.JpaUtil;
import ma.emsi.carbone.util.Navigator;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        stage.setMinWidth(760);
        stage.setMinHeight(600);

        Navigator.init(stage);
        // Initialise Hibernate en arrière-plan : le premier clic sur « Se connecter » ne bloque plus l'interface
        Thread prechauffage = new Thread(JpaUtil::getEntityManagerFactory, "jpa-init");
        prechauffage.setDaemon(true);
        prechauffage.start();
        Navigator.afficherLogin();
        stage.show();
    }

    @Override
    public void stop() {
        JpaUtil.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}