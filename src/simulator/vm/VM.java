package simulator.vm;

import simulator.cloudlet.Cloudlet;

public class VM {

    private int id;

    // VM capacity
    private int cpuCores;
    private int memoryMB;

    // Current utilization
    private int usedCpu = 0;
    private int usedMemory = 0;

    public VM(int id, int cpuCores, int memoryMB) {
        this.id = id;
        this.cpuCores = cpuCores;
        this.memoryMB = memoryMB;
    }

    public int getId() {
        return id;
    }

    public int getCpuCores() {
        return cpuCores;
    }

    public int getMemoryMB() {
        return memoryMB;
    }

    // -------- Capacity Check --------
    public synchronized boolean canExecute(Cloudlet c) {
        return (usedCpu + c.getCpuRequired() <= cpuCores)
            && (usedMemory + c.getMemoryRequired() <= memoryMB);
    }

    // -------- Cloudlet Execution --------
    public synchronized boolean executeCloudlet(Cloudlet c) {

        if (!canExecute(c)) {
            System.out.println(
                "VM " + id + " overloaded → Cloudlet " + c.getId() + " rejected"
            );
            return false;
        }

        // Reserve resources
        usedCpu += c.getCpuRequired();
        usedMemory += c.getMemoryRequired();

        c.markStart();

        try {
            Thread.sleep(c.getLength());
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        c.markFinish();

        // Release resources
        usedCpu -= c.getCpuRequired();
        usedMemory -= c.getMemoryRequired();

        System.out.println(
            "VM " + id +
            " executed Cloudlet " + c.getId() +
            " | Response Time = " + c.getResponseTime() + " ms"
        );

        return true;
    }

    // -------- Utilization Metrics --------
    public synchronized double getCpuUtilization() {
        return (double) usedCpu / cpuCores;
    }

    public synchronized double getMemoryUtilization() {
        return (double) usedMemory / memoryMB;
    }
}
