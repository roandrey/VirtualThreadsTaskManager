# Evaluarea performanței Virtual Threads în Java 21+ printr-un Task Manager personalizat

Proiect demonstrativ realizat pentru componenta de curs **Medii și Instrumente de Programare (MIP)** — *Universitatea Transilvania din Brașov* (Grupa `10LF252`).

Aplicația implementează un **Task Manager** în Java (fără dependențe externe, pe bază de API-uri standard din JDK) pentru a compara execuția concurentă între:
- **Platform Threads** (`Executors.newFixedThreadPool(200)`)
- **Virtual Threads** (`Executors.newVirtualThreadPerTaskExecutor()`, introdus prin **JEP 444 / Project Loom**)

Programul monitorizează în timp real starea sarcinilor (`Pending`, `Running`, `Completed`), vârful de memorie Heap (`Runtime.getRuntime()`) și numărul de fire native ale sistemului de operare (`ThreadMXBean`), permițând atât rularea interactivă cu afișare live, cât și rularea unei suite automate de benchmark cu export în fișierul `rezultate_benchmark.csv`.

## Structura proiectului

```text
VirtualThreadsTaskManager/
├── pom.xml
├── README.md
├── rezultate_benchmark.csv
└── src/
    └── main/
        └── java/
            └── ro/
                └── mip/
                    └── taskmanager/
                        ├── Main.java
                        ├── TaskManager.java
                        ├── TipTask.java
                        ├── RezultatExperiment.java
                        └── ExportCSV.java
