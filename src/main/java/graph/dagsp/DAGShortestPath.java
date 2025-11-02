
package graph.dagsp;

import graph.utils.Metrics;
import java.util.*;

public class DAGShortestPath {
    private final Map<Integer, List<int[]>> graph;
    private final List<Integer> topoOrder;
    private final int source;
    private final Metrics metrics;
    private int[] dist;
    private int[] parent;

    public DAGShortestPath(Map<Integer, List<int[]>> graph, List<Integer> topoOrder, int source) {
        this.graph = graph;
        this.topoOrder = topoOrder;
        this.source = source;
        this.metrics = new Metrics("DAGShortestPath");
    }

    public void run() {
        metrics.start();
        int n = graph.size();
        dist = new int[n];
        parent = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        dist[source] = 0;

        for (int u : topoOrder) {
            if (dist[u] != Integer.MAX_VALUE) {
                for (int[] edge : graph.getOrDefault(u, new ArrayList<>())) {
                    int v = edge[0], w = edge[1];
                    if (dist[v] > dist[u] + w) {
                        dist[v] = dist[u] + w;
                        parent[v] = u;
                        metrics.addOps(1);
                    }
                }
            }
        }
        metrics.stop();
    }

    public List<Integer> getPathTo(int src, int dest) {
        List<Integer> path = new ArrayList<>();
        for (int at = dest; at != -1; at = parent[at]) path.add(at);
        Collections.reverse(path);
        return path;
    }

    public int getFarthestNode() {
        int idx = 0, val = Integer.MIN_VALUE;
        for (int i = 0; i < dist.length; i++) {
            if (dist[i] != Integer.MAX_VALUE && dist[i] > val) {
                val = dist[i];
                idx = i;
            }
        }
        return idx;
    }

    public int[] getDistances() { return dist; }
    public Metrics getMetrics() { return metrics; }
}
