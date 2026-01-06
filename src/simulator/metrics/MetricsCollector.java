package simulator.metrics;

import simulator.results.SimulationResult;
import java.util.ArrayList;
import java.util.List;

public class MetricsCollector {

    private List<SimulationResult> results = new ArrayList<>();

    public void record(SimulationResult result) {
        results.add(result);
    }

    public int getTotalRequests() {
        return results.size();
    }

    public long getAverageResponseTime() {
        if (results.isEmpty()) return 0;

        long sum = 0;
        for (SimulationResult r : results) {
            sum += r.getResponseTime();
        }
        return sum / results.size();
    }

    public List<SimulationResult> getResults() {
        return results;
    }
}
