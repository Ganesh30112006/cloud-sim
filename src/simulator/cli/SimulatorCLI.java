package simulator.cli;

import simulator.metrics.MetricsCollector;
import simulator.service.SimulatorService;
import simulator.test.TestConfig;

import java.util.Scanner;

public class SimulatorCLI {

    public static void start() {

        try (Scanner sc = new Scanner(System.in)) {
        SimulatorService simulator = new SimulatorService();

        System.out.println("=== CLOUD SIMULATOR ===");
        System.out.println("1. Load Test");
        System.out.println("2. Stress Test");
        System.out.println("3. Spike Test");
        System.out.print("Choose test type: ");

        int choice = sc.nextInt();

        System.out.print("Requests per second: ");
        int rps = sc.nextInt();

        System.out.print("Duration (seconds): ");
        int duration = sc.nextInt();

        int step = 1;
        TestConfig.TestType type;

        switch (choice) {
            case 1:
                type = TestConfig.TestType.LOAD;
                break;
            case 2:
                type = TestConfig.TestType.STRESS;
                System.out.print("Step increment: ");
                step = sc.nextInt();
                break;
            case 3:
                type = TestConfig.TestType.SPIKE;
                break;
            default:
                System.out.println("Invalid choice!");
                return;
        }

        TestConfig config = new TestConfig(type, rps, duration, step);

        MetricsCollector metrics = simulator.runTest(config);

        System.out.println("\n--- TEST RESULTS ---");
        System.out.println("Total Requests: " + metrics.getTotalRequests());
        System.out.println("Average Response Time: "
                + metrics.getAverageResponseTime() + " ms");
        } // Close try-with-resources for Scanner
    }
}
