package graph.scc;

import java.util.*;

/**
 * Builds the condensation graph (DAG) from SCCs.
 * Each SCC is compressed into a single node.
 * If there is an edge from node in SCC_i → node in SCC_j (i ≠ j),
 * then add edge (i → j) in the condensation DAG.
 */
public class CondensationGraph {

    private final Map<Integer, List<Integer>> adj;  // original graph (unweighted)
    private final List<List<Integer>> sccs;         // list of SCCs
    private final Map<Integer, List<Integer>> condensedGraph;
    private final Map<Integer, Integer> nodeToComponent;

    public CondensationGraph(Map<Integer, List<Integer>> adj, List<List<Integer>> sccs) {
        this.adj = Objects.requireNonNull(adj, "adj cannot be null");
        this.sccs = Objects.requireNonNull(sccs, "sccs cannot be null");
        this.condensedGraph = new HashMap<>();
        this.nodeToComponent = new HashMap<>();
        build();
    }

    /** Build the condensation DAG */
    private void build() {
        // Map each original node -> its SCC index
        for (int i = 0; i < sccs.size(); i++) {
            for (int node : sccs.get(i)) {
                nodeToComponent.put(node, i);
            }
        }

        // Initialize empty adjacency list for each component (SCC)
        for (int i = 0; i < sccs.size(); i++) {
            condensedGraph.put(i, new ArrayList<>());
        }

        // Add edges between different components
        for (Map.Entry<Integer, List<Integer>> entry : adj.entrySet()) {
            int u = entry.getKey();
            Integer compU = nodeToComponent.get(u);
            if (compU == null) continue; // safety
            for (Integer v : entry.getValue()) {
                Integer compV = nodeToComponent.get(v);
                if (compV == null) continue; // safety
                if (!compU.equals(compV)) {
                    condensedGraph.get(compU).add(compV);
                }
            }
        }

        // Remove duplicate edges (keep unique sorted neighbor lists)
        for (Map.Entry<Integer, List<Integer>> e : new HashMap<>(condensedGraph).entrySet()) {
            List<Integer> neighbors = e.getValue();
            List<Integer> unique = new ArrayList<>(new LinkedHashSet<>(neighbors));
            Collections.sort(unique);
            condensedGraph.put(e.getKey(), unique);
        }
    }

    public Map<Integer, List<Integer>> getCondensedGraph() {
        return condensedGraph;
    }

    public Map<Integer, Integer> getNodeToComponentMap() {
        return nodeToComponent;
    }

    public void printCondensedGraph() {
        System.out.println("\nCondensation Graph (DAG of SCCs):");
        for (int u : condensedGraph.keySet()) {
            System.out.println("SCC " + u + " -> " + condensedGraph.get(u));
        }
    }
}
