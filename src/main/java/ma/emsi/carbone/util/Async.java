package ma.emsi.carbone.util;

import javafx.concurrent.Task;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Exécute un travail lourd (base de données) hors du thread JavaFX. */
public final class Async {

    private Async() {
    }

    public static <T> void executer(Supplier<T> travail,
                                    Consumer<T> surSucces,
                                    Consumer<Throwable> surErreur) {
        Task<T> tache = new Task<>() {
            @Override
            protected T call() {
                return travail.get();
            }
        };

        // onSucceeded et onFailed s'exécutent sur le thread JavaFX
        tache.setOnSucceeded(e -> surSucces.accept(tache.getValue()));
        tache.setOnFailed(e -> surErreur.accept(tache.getException()));

        Thread thread = new Thread(tache, "db-task");
        thread.setDaemon(true);
        thread.start();
    }
}