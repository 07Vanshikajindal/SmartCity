

package main;

import graph.scc.SCCFinder;
import graph.scc.CondensationGraph;
import graph.topo.TopologicalSort;
import graph.dagsp.DAGShortestPath;
import graph.dagsp.DAGLongestPath;
import graph.utils.MetricsRecorder;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Main driver for Smart City Assignment 4
 * Runs SCC → Condensation → Topological Sort → DAG Shortest & Longest Paths
 * Logs metrics (time + operation counters) to data/results.csv
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Smart City Assignment 4 ===");
        System.out.println("Select dataset to process:");
        System.out.println("1️⃣  Small dataset");
        System.out.println("2️⃣  Medium dataset");
        System.out.println("3️⃣  Large dataset");
        System.out.print("Enter your choice (1-3): ");

        Scanner scanner = new Scanner(System.in);
        int choice = 1;
        try {
            choice = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Invalid input. Defaulting to Small dataset.");
        }

        String datasetPath = switch (choice) {
            case 1 -> "data/small1.json";
            case 2 -> "data/medium1.json";
            case 3 -> "data/large1.json";
            default -> "data/small1.json";
        };

        System.out.println("\n📂 Loading dataset: " + datasetPath);

        try {
            // --- Load dataset ---
            JSONObject json = new JSONObject(new JSONTokener(new FileReader(datasetPath)));
            JSONArray edgesArray = json.getJSONArray("edges");
            int n = json.getInt("n");
            int source = json.getInt("source");

            // --- Build adjacency list ---
            Map<Integer, List<int[]>> adj = new HashMap<>();
            for (int i = 0; i < n; i++) adj.put(i, new ArrayList<>());
            for (int i = 0; i < edgesArray.length(); i++) {
                JSONObject e = edgesArray.getJSONObject(i);
                adj.get(e.getInt("u")).add(new int[]{e.getInt("v"), e.getInt("w")});
            }

            int m = edgesArray.length();
            MetricsRecorder metrics = new MetricsRecorder("data/results.csv");

            // --- 1️⃣ Run SCC Finder ---
            System.out.println("\n🔹 Running Tarjan SCC...");
            SCCFinder scc = new SCCFinder(adj);
            scc.run();
            metrics.record("SCC", scc.getMetrics(), datasetPath, n, m);
            System.out.println("SCCs found: " + scc.getSCCs());

            // --- 2️⃣ Build Condensation Graph ---
            System.out.println("\n🔹 Building Condensation Graph...");
            CondensationGraph condensation = new CondensationGraph(
                    scc.getAdjListSimple(),
                    scc.getSCCs()
            );
            Map<Integer, List<Integer>> condensed = condensation.getCondensedGraph();
            condensation.printCondensedGraph();

            // --- Convert to weighted (0-weight edges for simplicity) ---
            Map<Integer, List<int[]>> condensedWeighted = new HashMap<>();
            for (var entry : condensed.entrySet()) {
                List<int[]> list = new ArrayList<>();
                for (int v : entry.getValue()) list.add(new int[]{v, 0});
                condensedWeighted.put(entry.getKey(), list);
            }

            // --- 3️⃣ Topological Sort on Condensed DAG ---
            System.out.println("\n🔹 Running Topological Sort (on condensation DAG)...");
            TopologicalSort topo = new TopologicalSort(condensedWeighted);
            List<Integer> topoOrder = topo.run();
            metrics.record("Topological Sort", topo.getMetrics(), datasetPath, n, m);
            System.out.println("Topological Order (components): " + topoOrder);

            // --- 4️⃣ Shortest Path in Condensed DAG ---
            System.out.println("\n🔹 Running DAG Shortest Path...");
            DAGShortestPath dagSP = new DAGShortestPath(condensedWeighted, topoOrder, 0);
            dagSP.run();
            metrics.record("Shortest Path", dagSP.getMetrics(), datasetPath, n, m);
            System.out.println("Shortest distances: " + Arrays.toString(dagSP.getDistances()));
            System.out.println("Shortest Path Example: " + dagSP.getPathTo(0, dagSP.getFarthestNode()));

            // --- 5️⃣ Longest Path in Condensed DAG ---
            System.out.println("\n🔹 Running DAG Longest Path (Critical Path)...");
            DAGLongestPath dagLP = new DAGLongestPath(condensedWeighted, topoOrder, 0);
            dagLP.run();
            metrics.record("Longest Path", dagLP.getMetrics(), datasetPath, n, m);
            System.out.println("Longest distances: " + Arrays.toString(dagLP.getDistances()));
            System.out.println("Critical Path length: " + dagLP.getCriticalPathLength());
            System.out.println("Critical Path: " + dagLP.getCriticalPath());

            // ✅ Save metrics summary
            metrics.save();
            System.out.println("\n✅ All results logged to data/results.csv");

        } catch (IOException e) {
            System.err.println("❌ Error loading dataset: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
