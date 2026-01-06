package simulator.main;

import simulator.cli.SimulatorCLI;

public class SimulationRunner {

    public static void main(String[] args) {

        // Entry point for the simulator
        // Currently runs in CLI mode

        System.out.println("Starting Cloud Simulator...\n");

        SimulatorCLI.start();

        System.out.println("\nSimulation finished.");
    }
}
