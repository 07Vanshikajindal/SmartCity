
package graph.topo;

import graph.utils.Metrics;
import java.util.*;

public class TopologicalSort {
    private final Map<Integer, List<int[]>> graph;
    private final Metrics metrics;

    public TopologicalSort(Map<Integer, List<int[]>> graph) {
        this.graph = graph;
        this.metrics = new Metrics("TopologicalSort");
    }

    public List<Integer> run() {
        metrics.start();
        Map<Integer, Integer> indegree = new HashMap<>();
        for (Integer node : graph.keySet())
            indegree.put(node, 0);
        for (var edges : graph.values())
            for (int[] e : edges)
                indegree.put(e[0], indegree.get(e[0]) + 1);

        Queue<Integer> q = new LinkedList<>();
        for (var entry : indegree.entrySet())
            if (entry.getValue() == 0) q.add(entry.getKey());

        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int node = q.poll();
            order.add(node);
            for (int[] e : graph.getOrDefault(node, new ArrayList<>())) {
                int to = e[0];
                indegree.put(to, indegree.get(to) - 1);
                if (indegree.get(to) == 0) q.add(to);
                metrics.addOps(1);
            }
        }
        metrics.stop();
        return order;
    }

    public Metrics getMetrics() {
        return metrics;
    }
}

