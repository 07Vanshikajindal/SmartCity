
package graph.scc;

import graph.utils.Metrics;
import java.util.*;

/**
 * Tarjan's Strongly Connected Components (SCC) algorithm.
 * Works on a directed graph and finds all SCCs.
 *
 * Each SCC is a list of vertices that are mutually reachable.
 */
public class SCCFinder {

    private final Map<Integer, List<int[]>> graph;  // Weighted adjacency list
    private final List<List<Integer>> sccs = new ArrayList<>();
    private final Metrics metrics;

    public SCCFinder(Map<Integer, List<int[]>> graph) {
        this.graph = graph;
        this.metrics = new Metrics("SCCFinder");
    }

    /** Runs Tarjan's algorithm to find SCCs. */
    public void run() {
        metrics.start();
        int n = graph.size();
        int[] ids = new int[n];
        int[] low = new int[n];
        boolean[] onStack = new boolean[n];
        Arrays.fill(ids, -1);
        Stack<Integer> stack = new Stack<>();
        int id = 0;

        for (int i = 0; i < n; i++) {
            if (ids[i] == -1)
                id = dfs(i, id, ids, low, stack, onStack);
        }
        metrics.stop();
    }

    /** Depth-first search used by Tarjan’s algorithm. */
    private int dfs(int at, int id, int[] ids, int[] low,
                    Stack<Integer> stack, boolean[] onStack) {
        metrics.addOps(1);
        stack.push(at);
        onStack[at] = true;
        ids[at] = low[at] = id++;

        for (int[] edge : graph.getOrDefault(at, new ArrayList<>())) {
            int to = edge[0];
            if (ids[to] == -1)
                id = dfs(to, id, ids, low, stack, onStack);
            if (onStack[to])
                low[at] = Math.min(low[at], low[to]);
        }

        // Found one SCC
        if (ids[at] == low[at]) {
            List<Integer> scc = new ArrayList<>();
            while (true) {
                int node = stack.pop();
                onStack[node] = false;
                scc.add(node);
                if (node == at) break;
            }
            sccs.add(scc);
        }
        return id;
    }

    /** Returns all SCCs found. */
    public List<List<Integer>> getSCCs() {
        return sccs;
    }

    /** Returns metrics (time and operation count). */
    public Metrics getMetrics() {
        return metrics;
    }

    /**
     * Converts weighted adjacency list (Map<Integer, List<int[]>>)
     * into an unweighted adjacency list (Map<Integer, List<Integer>>)
     * for CondensationGraph.
     */
    public Map<Integer, List<Integer>> getAdjListSimple() {
        Map<Integer, List<Integer>> simpleAdj = new HashMap<>();
        for (var entry : graph.entrySet()) {
            List<Integer> neighbors = new ArrayList<>();
            for (int[] edge : entry.getValue()) {
                neighbors.add(edge[0]);
            }
            simpleAdj.put(entry.getKey(), neighbors);
        }
        return simpleAdj;
    }
}
