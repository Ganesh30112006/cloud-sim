package simulator.load;

import simulator.broker.DatacenterBroker;
import simulator.cloudlet.Cloudlet;

public class LoadGenerator {

    private DatacenterBroker broker;

    public LoadGenerator(DatacenterBroker broker) {
        this.broker = broker;
    }

    // ---------------- LOAD TEST ----------------
    // Constant request rate
    public void loadTest(int requestsPerSecond, int durationSeconds) {

        int cloudletId = 1;
        long interval = 1000 / requestsPerSecond;

        long endTime = System.currentTimeMillis()
                + (durationSeconds * 1000);

        while (System.currentTimeMillis() < endTime) {

            Cloudlet cloudlet = new Cloudlet(
                cloudletId++,   // id
                300,            // execution time (ms)
                1,              // CPU required
                512             // Memory required (MB)
            );

            broker.submitCloudlet(cloudlet);

            try {
                Thread.sleep(interval);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    // ---------------- STRESS TEST ----------------
    // Increasing request rate
    public void stressTest(int startRate, int step, int durationSeconds) {

        int cloudletId = 1;
        int currentRate = startRate;

        for (int second = 0; second < durationSeconds; second++) {

            long interval = 1000 / currentRate;

            for (int i = 0; i < currentRate; i++) {

                Cloudlet cloudlet = new Cloudlet(
                    cloudletId++,   // id
                    300,            // execution time (ms)
                    1,              // CPU required
                    512             // Memory required (MB)
                );

                broker.submitCloudlet(cloudlet);

                try {
                    Thread.sleep(interval);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            currentRate += step; // increase load each second
        }
    }
}
