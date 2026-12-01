package ro.mip.taskmanager;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ExportCSV {

    public static void salveazaRezultate(List<RezultatExperiment> rezultate, String numeFisier) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(numeFisier))) {
            writer.write("TipExecutor,TipTask,NumarTaskuri,DurataTotalaMs,ThroughputTaskuriPeSec,VarfMemorieHeapMB,VarfThreaduriOS");
            writer.newLine();

            for (RezultatExperiment r : rezultate) {
                writer.write(r.toCsvRow());
                writer.newLine();
            }
            System.out.println("\nRezultatele au fost exportate cu succes in fisierul: " + numeFisier);
        } catch (IOException e) {
            System.err.println("Eroare la salvarea fisierului CSV: " + e.getMessage());
        }
    }
}