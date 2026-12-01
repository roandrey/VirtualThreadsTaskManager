package ro.mip.taskmanager;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class TaskManager {

    private static final int DIMENSIUNE_POOL_PLATFORM = 200;
    private static final long DURATA_SIMULARE_IO_MS = 100;
    private static final int LIMITA_NUMERE_PRIME = 15_000;

    public RezultatExperiment executaExperiment(
            boolean folosesteVirtualThreads,
            TipTask tipTask,
            int numarTaskuri,
            boolean afisareLive) {

        String numeExecutor = folosesteVirtualThreads
                ? "VirtualThreads"
                : "PlatformThreads(" + DIMENSIUNE_POOL_PLATFORM + ")";

        AtomicInteger inAsteptare = new AtomicInteger(numarTaskuri);
        AtomicInteger inExecutie = new AtomicInteger(0);
        AtomicInteger finalizate = new AtomicInteger(0);

        AtomicLong varfMemorieMB = new AtomicLong(0);
        AtomicInteger varfThreaduriOS = new AtomicInteger(0);
        AtomicBoolean monitorActiv = new AtomicBoolean(true);

        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        Runtime runtime = Runtime.getRuntime();

        // Fir separat de monitorizare a starii task-urilor si a resurselor JVM
        Thread firMonitor = Thread.ofPlatform().daemon(true).name("TaskMonitor").start(() -> {
            long ultimaAfisare = 0;
            while (monitorActiv.get()) {
                long memorieFolositaMB = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
                int threaduriOS = threadBean.getThreadCount();

                if (memorieFolositaMB > varfMemorieMB.get()) {
                    varfMemorieMB.set(memorieFolositaMB);
                }
                if (threaduriOS > varfThreaduriOS.get()) {
                    varfThreaduriOS.set(threaduriOS);
                }

                long acum = System.currentTimeMillis();
                if (afisareLive && (acum - ultimaAfisare >= 500)) {
                    System.out.printf("[LIVE - %s] Pending: %d | Running: %d | Completed: %d | Heap: %d MB | OS Threads: %d%n",
                            numeExecutor,
                            inAsteptare.get(),
                            inExecutie.get(),
                            finalizate.get(),
                            memorieFolositaMB,
                            threaduriOS);
                    ultimaAfisare = acum;
                }

                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });

        long timpStart = System.nanoTime();

        try (ExecutorService executor = folosesteVirtualThreads
                ? Executors.newVirtualThreadPerTaskExecutor()
                : Executors.newFixedThreadPool(DIMENSIUNE_POOL_PLATFORM)) {

            for (int i = 0; i < numarTaskuri; i++) {
                executor.submit(() -> {
                    inAsteptare.decrementAndGet();
                    inExecutie.incrementAndGet();
                    try {
                        executaSarcina(tipTask);
                    } finally {
                        inExecutie.decrementAndGet();
                        finalizate.incrementAndGet();
                    }
                });
            }
        } // AutoCloseable asteapta automat finalizarea tuturor task-urilor

        long timpFinal = System.nanoTime();
        monitorActiv.set(false);
        try {
            firMonitor.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long durataTotalaMs = (timpFinal - timpStart) / 1_000_000;
        double durataSecunde = Math.max(durataTotalaMs, 1) / 1000.0;
        double throughput = numarTaskuri / durataSecunde;

        return new RezultatExperiment(
                numeExecutor,
                tipTask,
                numarTaskuri,
                durataTotalaMs,
                throughput,
                varfMemorieMB.get(),
                varfThreaduriOS.get()
        );
    }

    private void executaSarcina(TipTask tipTask) {
        switch (tipTask) {
            case IO_BOUND -> {
                try {
                    Thread.sleep(DURATA_SIMULARE_IO_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            case CPU_BOUND -> numaraPrime(LIMITA_NUMERE_PRIME);
            case IO_PINNED -> {
                Object lacatLocal = new Object();
                synchronized (lacatLocal) {
                    try {
                        Thread.sleep(DURATA_SIMULARE_IO_MS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
    }

    private int numaraPrime(int limita) {
        int contor = 0;
        for (int n = 2; n <= limita; n++) {
            boolean estePrim = true;
            for (int d = 2; d * d <= n; d++) {
                if (n % d == 0) {
                    estePrim = false;
                    break;
                }
            }
            if (estePrim) {
                contor++;
            }
        }
        return contor;
    }
}