package simulator.test;

public class TestConfig {

    public enum TestType {
        LOAD,
        STRESS,
        SPIKE
    }

    private TestType testType;
    private int requestsPerSecond;
    private int durationSeconds;
    private int step; // used for stress test

    public TestConfig(TestType testType, int requestsPerSecond, int durationSeconds, int step) {
        this.testType = testType;
        this.requestsPerSecond = requestsPerSecond;
        this.durationSeconds = durationSeconds;
        this.step = step;
    }

    public TestType getTestType() {
        return testType;
    }

    public int getRequestsPerSecond() {
        return requestsPerSecond;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public int getStep() {
        return step;
    }
}
