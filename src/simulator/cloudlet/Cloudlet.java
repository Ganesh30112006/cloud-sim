package simulator.cloudlet;

public class Cloudlet {

    private int id;

    // Execution time in milliseconds
    private int length;

    // Resource requirements
    private int cpuRequired;
    private int memoryRequired; // MB

    // Timing
    private long startTime;
    private long finishTime;

    public Cloudlet(int id, int length, int cpuRequired, int memoryRequired) {
        this.id = id;
        this.length = length;
        this.cpuRequired = cpuRequired;
        this.memoryRequired = memoryRequired;
    }

    // -------- Getters --------
    public int getId() {
        return id;
    }

    public int getLength() {
        return length;
    }

    public int getCpuRequired() {
        return cpuRequired;
    }

    public int getMemoryRequired() {
        return memoryRequired;
    }

    // -------- Execution Timing --------
    public void markStart() {
        startTime = System.currentTimeMillis();
    }

    public void markFinish() {
        finishTime = System.currentTimeMillis();
    }

    public long getResponseTime() {
        if (finishTime == 0 || startTime == 0) {
            return 0;
        }
        return finishTime - startTime;
    }
}
