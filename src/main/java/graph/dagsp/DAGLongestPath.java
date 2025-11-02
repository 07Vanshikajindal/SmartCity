
package graph.dagsp;

import graph.utils.Metrics;
import java.util.*;

public class DAGLongestPath {
    private final Map<Integer, List<int[]>> graph;
    private final List<Integer> topoOrder;
    private final int source;
    private final Metrics metrics;
    private int[] dist;
    private int[] parent;

    public DAGLongestPath(Map<Integer, List<int[]>> graph, List<Integer> topoOrder, int source) {
        this.graph = graph;
        this.topoOrder = topoOrder;
        this.source = source;
        this.metrics = new Metrics("DAGLongestPath");
    }

    public void run() {
        metrics.start();
        int n = graph.size();
        dist = new int[n];
        parent = new int[n];
        Arrays.fill(dist, Integer.MIN_VALUE);
        Arrays.fill(parent, -1);
        dist[source] = 0;

        for (int u : topoOrder) {
            if (dist[u] != Integer.MIN_VALUE) {
                for (int[] edge : graph.getOrDefault(u, new ArrayList<>())) {
                    int v = edge[0], w = edge[1];
                    if (dist[v] < dist[u] + w) {
                        dist[v] = dist[u] + w;
                        parent[v] = u;
                        metrics.addOps(1);
                    }
                }
            }
        }
        metrics.stop();
    }

    public int getCriticalPathLength() {
        return Arrays.stream(dist).max().orElse(Integer.MIN_VALUE);
    }

    public List<Integer> getCriticalPath() {
        int end = 0;
        int maxVal = Integer.MIN_VALUE;
        for (int i = 0; i < dist.length; i++) {
            if (dist[i] > maxVal) {
                maxVal = dist[i];
                end = i;
            }
        }
        List<Integer> path = new ArrayList<>();
        for (int at = end; at != -1; at = parent[at]) path.add(at);
        Collections.reverse(path);
        return path;
    }

    public int[] getDistances() { return dist; }
    public Metrics getMetrics() { return metrics; }
}

