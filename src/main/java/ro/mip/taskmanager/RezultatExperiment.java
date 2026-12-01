package ro.mip.taskmanager;

import java.util.Locale;

public record RezultatExperiment(
        String tipExecutor,
        TipTask tipTask,
        int numarTaskuri,
        long durataTotalaMs,
        double throughputTaskuriPeSec,
        long varfMemorieHeapMB,
        int varfThreaduriOS
) {
    public String toCsvRow() {
        return String.format(Locale.US, "%s,%s,%d,%d,%.2f,%d,%d",
                tipExecutor,
                tipTask.name(),
                numarTaskuri,
                durataTotalaMs,
                throughputTaskuriPeSec,
                varfMemorieHeapMB,
                varfThreaduriOS);
    }
}