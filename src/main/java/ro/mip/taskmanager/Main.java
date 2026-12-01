package ro.mip.taskmanager;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        TaskManager manager = new TaskManager();
        Scanner scanner = new Scanner(System.in);

        afiseazaInfoSistem();

        while (true) {
            System.out.println("\n=== TASK MANAGER JAVA 21+ (VIRTUAL VS PLATFORM THREADS) ===");
            System.out.println("1. Rulare personalizata (cu monitorizare LIVE)");
            System.out.println("2. Rulare suita completa de benchmark (genereaza CSV pentru articol)");
            System.out.println("0. Iesire");
            System.out.print("Alege optiunea: ");

            int optiune = citesteIntreg(scanner);

            if (optiune == 0) {
                System.out.println("Program incheiat.");
                break;
            } else if (optiune == 1) {
                ruleazaModPersonalizat(manager, scanner);
            } else if (optiune == 2) {
                ruleazaSuitaBenchmark(manager);
            } else {
                System.out.println("Optiune invalida.");
            }
        }
    }

    private static void afiseazaInfoSistem() {
        System.out.println("=== MEDIU DE EXECUTIE (PENTRU SECTIUNEA DE SETUP EXPERIMENTAL) ===");
        System.out.println("Versiune Java: " + System.getProperty("java.version"));
        System.out.println("JVM: " + System.getProperty("java.vm.name"));
        System.out.println("Sistem de operare: " + System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ")");
        System.out.println("Nuclee logice CPU disponibile: " + Runtime.getRuntime().availableProcessors());
        System.out.println("Memorie Heap maxima alocata (-Xmx): " + (Runtime.getRuntime().maxMemory() / (1024 * 1024)) + " MB");
    }

    private static void ruleazaModPersonalizat(TaskManager manager, Scanner scanner) {
        System.out.println("\nAlege tipul de executor:");
        System.out.println("1. Platform Threads (FixedThreadPool 200)");
        System.out.println("2. Virtual Threads (Project Loom)");
        System.out.print("Optiune: ");
        boolean virtual = citesteIntreg(scanner) == 2;

        System.out.println("\nAlege tipul de task:");
        System.out.println("1. " + TipTask.IO_BOUND.getDescriere());
        System.out.println("2. " + TipTask.CPU_BOUND.getDescriere());
        System.out.println("3. " + TipTask.IO_PINNED.getDescriere());
        System.out.print("Optiune: ");
        int optTask = citesteIntreg(scanner);
        TipTask tipTask = switch (optTask) {
            case 2 -> TipTask.CPU_BOUND;
            case 3 -> TipTask.IO_PINNED;
            default -> TipTask.IO_BOUND;
        };

        System.out.print("\nIntrodu numarul de task-uri (ex. 5000): ");
        int nrTaskuri = citesteIntreg(scanner);

        System.out.println("\nPornire executie...");
        RezultatExperiment rezultat = manager.executaExperiment(virtual, tipTask, nrTaskuri, true);
        afiseazaTabel(List.of(rezultat));
    }

    private static void ruleazaSuitaBenchmark(TaskManager manager) {
        List<RezultatExperiment> rezultate = new ArrayList<>();

        System.out.println("\n[1/4] Warm-up JVM (JIT compilation)...");
        manager.executaExperiment(false, TipTask.IO_BOUND, 200, false);
        manager.executaExperiment(true, TipTask.IO_BOUND, 200, false);

        int[] scenariiIO = {1_000, 5_000, 10_000};
        System.out.println("[2/4] Rulare experimente I/O-Bound...");
        for (int nr : scenariiIO) {
            curataMemorie();
            rezultate.add(manager.executaExperiment(false, TipTask.IO_BOUND, nr, false));
            curataMemorie();
            rezultate.add(manager.executaExperiment(true, TipTask.IO_BOUND, nr, false));
        }

        System.out.println("[3/4] Rulare experimente CPU-Bound (2000 task-uri)...");
        curataMemorie();
        rezultate.add(manager.executaExperiment(false, TipTask.CPU_BOUND, 2_000, false));
        curataMemorie();
        rezultate.add(manager.executaExperiment(true, TipTask.CPU_BOUND, 2_000, false));

        System.out.println("[4/4] Rulare experiment Thread Pinning (500 task-uri cu synchronized)...");
        curataMemorie();
        rezultate.add(manager.executaExperiment(false, TipTask.IO_PINNED, 500, false));
        curataMemorie();
        rezultate.add(manager.executaExperiment(true, TipTask.IO_PINNED, 500, false));

        afiseazaTabel(rezultate);
        ExportCSV.salveazaRezultate(rezultate, "rezultate_benchmark.csv");
    }

    private static void curataMemorie() {
        System.gc();
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void afiseazaTabel(List<RezultatExperiment> rezultate) {
        System.out.println("\n-------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-22s | %-10s | %10s | %11s | %14s | %11s | %10s%n",
                "Executor", "Tip Task", "Nr. Task", "Durata (ms)", "Throughput/s", "Peak Heap", "OS Threads");
        System.out.println("-------------------------------------------------------------------------------------------------------------");
        for (RezultatExperiment r : rezultate) {
            System.out.printf("%-22s | %-10s | %10d | %11d | %14.2f | %8d MB | %10d%n",
                    r.tipExecutor(),
                    r.tipTask().name(),
                    r.numarTaskuri(),
                    r.durataTotalaMs(),
                    r.throughputTaskuriPeSec(),
                    r.varfMemorieHeapMB(),
                    r.varfThreaduriOS());
        }
        System.out.println("-------------------------------------------------------------------------------------------------------------");
    }

    private static int citesteIntreg(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print("Introdu un numar valid: ");
        }
        return scanner.nextInt();
    }
}