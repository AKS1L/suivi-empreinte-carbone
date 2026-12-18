package ma.emsi.carbone.util;

import ma.emsi.carbone.model.Activite;
import ma.emsi.carbone.service.ValidationException;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public final class CsvExporter {

    private static final String SEP = ";";

    private CsvExporter() {
    }

    public static void exporterActivites(File fichier, List<Activite> activites) {
        try (BufferedWriter w = Files.newBufferedWriter(fichier.toPath(), StandardCharsets.UTF_8)) {

            w.write('\uFEFF'); // BOM : accents reconnus par Excel
            w.write(String.join(SEP,
                    "Date", "Description", "Catégorie", "Facteur",
                    "Quantité", "Unité", "Facteur utilisé", "Émissions (kg CO2e)"));
            w.newLine();

            for (Activite a : activites) {
                w.write(String.join(SEP,
                        UiUtils.FORMAT_DATE.format(a.getDateActivite()),
                        echapper(a.getDescription()),
                        echapper(a.getCategorie().getNomCategorie()),
                        echapper(a.getFacteurEmission().getNomFacteur()),
                        a.getQuantite().toPlainString(),
                        echapper(a.getUnite()),
                        a.getFacteurUtilise().toPlainString(),
                        a.getEmissionsCo2e().toPlainString()));
                w.newLine();
            }

        } catch (IOException e) {
            throw new ValidationException("Export impossible : " + e.getMessage(), e);
        }
    }

    private static String echapper(String valeur) {
        if (valeur == null) {
            return "";
        }
        if (valeur.contains(SEP) || valeur.contains("\"") || valeur.contains("\n")) {
            return "\"" + valeur.replace("\"", "\"\"") + "\"";
        }
        return valeur;
    }
}