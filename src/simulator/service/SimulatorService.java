package simulator.service;

import simulator.broker.DatacenterBroker;
import simulator.datacenter.Datacenter;
import simulator.host.Host;
import simulator.vm.VM;
import simulator.load.LoadGenerator;
import simulator.metrics.MetricsCollector;
import simulator.test.TestConfig;
import simulator.test.TestController;

public class SimulatorService {

    private DatacenterBroker broker;

    public SimulatorService() {

        Datacenter datacenter = new Datacenter();
        broker = new DatacenterBroker();

        // ---------- Host ----------
        Host host1 = new Host(1);
        datacenter.addHost(host1);

        // ---------- VMs with REAL capacity ----------
        VM vm1 = new VM(
            1,      // VM ID
            2,      // CPU cores
            2048    // Memory (MB)
        );

        VM vm2 = new VM(
            2,      // VM ID
            4,      // CPU cores
            4096    // Memory (MB)
        );

        // ---------- Register VMs ----------
        broker.submitVM(host1, vm1);
        broker.submitVM(host1, vm2);
    }

    // ---------- Run Test ----------
    public MetricsCollector runTest(TestConfig config) {

        LoadGenerator generator = new LoadGenerator(broker);
        TestController controller = new TestController(generator);

        controller.runTest(config);

        return broker.getMetrics();
    }
}
