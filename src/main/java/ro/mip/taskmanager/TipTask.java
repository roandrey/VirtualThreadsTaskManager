package ro.mip.taskmanager;

public enum TipTask {
    IO_BOUND("I/O-Bound (Simulare asteptare retea/DB)"),
    CPU_BOUND("CPU-Bound (Calcul intensiv numere prime)"),
    IO_PINNED("I/O-Bound cu synchronized (Thread Pinning)");

    private final String descriere;

    TipTask(String descriere) {
        this.descriere = descriere;
    }

    public String getDescriere() {
        return descriere;
    }
}