package simulator.test;

import simulator.load.LoadGenerator;

public class TestController {

    private LoadGenerator generator;

    public TestController(LoadGenerator generator) {
        this.generator = generator;
    }

    public void runTest(TestConfig config) {

        switch (config.getTestType()) {

            case LOAD:
                generator.loadTest(
                        config.getRequestsPerSecond(),
                        config.getDurationSeconds()
                );
                break;

            case STRESS:
                generator.stressTest(
                        config.getRequestsPerSecond(),
                        config.getStep(),
                        config.getDurationSeconds()
                );
                break;

            case SPIKE:
                generator.loadTest(
                        config.getRequestsPerSecond() * 5,
                        config.getDurationSeconds()
                );
                break;
        }
    }
}
