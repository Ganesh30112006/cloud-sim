package simulator.broker;

import simulator.cloudlet.Cloudlet;
import simulator.host.Host;
import simulator.vm.VM;
import simulator.metrics.MetricsCollector;
import simulator.results.SimulationResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatacenterBroker {

    private List<VM> vmList = new ArrayList<>();
    private Map<VM, Host> vmHostMap = new HashMap<>();

    private MetricsCollector metrics = new MetricsCollector();

    // ---------------- Register VM ----------------
    public void submitVM(Host host, VM vm) {
        host.addVM(vm);
        vmList.add(vm);
        vmHostMap.put(vm, host);
    }

    // ---------------- Capacity-aware Scheduling ----------------
    public void submitCloudlet(Cloudlet cloudlet) {

        for (VM vm : vmList) {

            // Try executing on this VM
            boolean executed = vm.executeCloudlet(cloudlet);

            if (executed) {

                Host host = vmHostMap.get(vm);

                // Record metrics ONLY if executed
                metrics.record(
                    new SimulationResult(
                        cloudlet.getId(),
                        vm.getId(),
                        host.getId(),
                        cloudlet.getResponseTime()
                    )
                );

                return; // Cloudlet successfully executed
            }
        }

        // No VM could execute this cloudlet
        System.out.println(
            "Cloudlet " + cloudlet.getId() +
            " dropped (insufficient VM resources)"
        );
    }

    public MetricsCollector getMetrics() {
        return metrics;
    }
}
