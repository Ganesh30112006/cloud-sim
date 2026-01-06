package simulator.results;

public class SimulationResult {

    private int cloudletId;
    private int vmId;
    private int hostId;
    private long responseTime;

    public SimulationResult(int cloudletId, int vmId, int hostId, long responseTime) {
        this.cloudletId = cloudletId;
        this.vmId = vmId;
        this.hostId = hostId;
        this.responseTime = responseTime;
    }

    public int getCloudletId() {
        return cloudletId;
    }

    public int getVmId() {
        return vmId;
    }

    public int getHostId() {
        return hostId;
    }

    public long getResponseTime() {
        return responseTime;
    }
}
