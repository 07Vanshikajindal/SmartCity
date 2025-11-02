package tests;

import graph.scc.SCCFinder;
import graph.topo.TopologicalSort;
import graph.dagsp.DAGShortestPath;
import graph.dagsp.DAGLongestPath;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests adapted to the actual class APIs in the project.
 */
public class GraphTest {

    @Test
    void testSCCFinder_SimpleCycle() {
        // Create a simple cycle: 0 -> 1 -> 2 -> 0
        Map<Integer, List<int[]>> graph = new HashMap<>();
        // Use list<int[]> even for unweighted representation so APIs match project
        graph.put(0, Arrays.asList(new int[]{1, 0}));
        graph.put(1, Arrays.asList(new int[]{2, 0}));
        graph.put(2, Arrays.asList(new int[]{0, 0}));

        SCCFinder sccFinder = new SCCFinder(graph);
        sccFinder.run();
        List<List<Integer>> sccs = sccFinder.getSCCs();

        assertEquals(1, sccs.size(), "All nodes should form one SCC");
        List<Integer> comp = sccs.get(0);
        assertTrue(comp.containsAll(Arrays.asList(0, 1, 2)));
    }

    @Test
    void testSCCFinder_DisconnectedComponents() {
        // Graph: 0->1, 2->3 (no cycles)
        Map<Integer, List<int[]>> graph = new HashMap<>();
        graph.put(0, Arrays.asList(new int[]{1, 0}));
        graph.put(1, new ArrayList<>());
        graph.put(2, Arrays.asList(new int[]{3, 0}));
        graph.put(3, new ArrayList<>());

        SCCFinder sccFinder = new SCCFinder(graph);
        sccFinder.run();
        List<List<Integer>> sccs = sccFinder.getSCCs();

        // every node is its own SCC (no cycles)
        assertEquals(4, sccs.size(), "Each node should be its own SCC");
    }

    @Test
    void testTopologicalSort_BasicDAG() {
        // DAG: 0->1, 1->2, 2->3
        Map<Integer, List<int[]>> dag = new HashMap<>();
        dag.put(0, Arrays.asList(new int[]{1, 0}));
        dag.put(1, Arrays.asList(new int[]{2, 0}));
        dag.put(2, Arrays.asList(new int[]{3, 0}));
        dag.put(3, new ArrayList<>());

        TopologicalSort topo = new TopologicalSort(dag);
        List<Integer> order = topo.run();

        // order must contain all nodes and respect edges
        assertEquals(4, order.size());
        assertTrue(indexOf(order, 0) < indexOf(order, 1));
        assertTrue(indexOf(order, 1) < indexOf(order, 2));
        assertTrue(indexOf(order, 2) < indexOf(order, 3));
    }

    @Test
    void testDAGShortestPath_Simple() {
        // DAG with weights: 0->1(3), 1->2(2), 0->2(10)
        Map<Integer, List<int[]>> graph = new HashMap<>();
        graph.put(0, Arrays.asList(new int[]{1, 3}, new int[]{2, 10}));
        graph.put(1, Arrays.asList(new int[]{2, 2}));
        graph.put(2, new ArrayList<>());

        // topo order for this graph is [0,1,2]
        TopologicalSort topo = new TopologicalSort(graph);
        List<Integer> topoOrder = topo.run();

        DAGShortestPath sp = new DAGShortestPath(graph, topoOrder, 0);
        sp.run();
        int[] dist = sp.getDistances();

        assertEquals(0, dist[0]);
        assertEquals(3, dist[1]);
        assertEquals(5, dist[2]);  // 0->1->2 = 3+2=5
    }

    @Test
    void testDAGLongestPath_Simple() {
        // DAG: 0->1(1), 1->2(2), 0->2(5)
        Map<Integer, List<int[]>> graph = new HashMap<>();
        graph.put(0, Arrays.asList(new int[]{1, 1}, new int[]{2, 5}));
        graph.put(1, Arrays.asList(new int[]{2, 2}));
        graph.put(2, new ArrayList<>());

        TopologicalSort topo = new TopologicalSort(graph);
        List<Integer> topoOrder = topo.run();

        DAGLongestPath lp = new DAGLongestPath(graph, topoOrder, 0);
        lp.run();
        int[] dist = lp.getDistances();

        assertEquals(5, dist[2], "Longest distance should follow the heaviest edge");
    }

    // helper to find index (returns large value if not found)
    private int indexOf(List<Integer> list, int val) {
        int i = list.indexOf(val);
        return i >= 0 ? i : Integer.MAX_VALUE/2;
    }
}
