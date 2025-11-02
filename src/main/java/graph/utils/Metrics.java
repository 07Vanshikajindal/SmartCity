
package graph.utils;

public class Metrics {
    private final String name;
    private long startTime;
    private long endTime;
    private int operations;

    public Metrics(String name) {
        this.name = name;
    }

    public void start() {
        startTime = System.nanoTime();
    }

    public void stop() {
        endTime = System.nanoTime();
    }

    public void addOps(int count) {
        operations += count;
    }

    public String getName() {
        return name;
    }

    public long getTime() {
        return (endTime - startTime);
    }

    public int getOps() {
        return operations;
    }
}
