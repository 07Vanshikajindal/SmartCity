# 🏙️ Smart City Scheduling – Assignment 4

### *Graph Algorithms: SCC → Condensation → Topological Sort → DAG Shortest & Longest Path*

**Author:** Vanshika Jindal
**Date:**  3 November 2025
**Course:** Design and Analysis of Algorithms

---

## 📘 1. Introduction

This project integrates **Strongly Connected Components (SCC)**, **Condensation Graphs**, **Topological Sorting**, and **Shortest/Longest Path** computations in **Directed Acyclic Graphs (DAGs)**.

The goal is to simulate **Smart City / Smart Campus scheduling**, where maintenance and analytics tasks have dependency chains, and we must:

* Detect cycles (mutually dependent tasks)
* Simplify the graph via SCC condensation
* Order all tasks topologically
* Compute **Shortest** and **Critical (Longest)** paths for scheduling and resource planning.

---

## 🗂️ 2. Dataset Summary

### **Data Files**

Nine JSON datasets are available under `/data/`, each with increasing size and complexity.
The following three were used for benchmarking:

| Dataset      | Nodes (n) | Edges (m) | Structure Type   | Description                             |
| ------------ | --------- | --------- | ---------------- | --------------------------------------- |
| small1.json  | 6         | 5         | Sparse Graph     | Simple tasks with one small cycle       |
| medium1.json | 12        | 12        | Moderate Density | Mixed cycles and DAG dependencies       |
| large1.json  | 25        | 9         | Sparse DAG       | Mostly acyclic, with few feedback edges |

### **Weight Model**

* Each edge `(u, v)` has an integer weight `w` representing **task duration** or **cost**.
* Weights are randomly assigned within the range **1–5** in all datasets.

---

## ⚙️ 3. Algorithms Used

| Step                     | Algorithm                           | Description                                       | Complexity |
| ------------------------ | ----------------------------------- | ------------------------------------------------- | ---------- |
| **SCC Detection**        | Tarjan’s Algorithm                  | Finds all strongly connected components in O(V+E) | Linear     |
| **Condensation**         | SCC DAG Builder                     | Creates a new DAG where each SCC is one node      | Linear     |
| **Topological Sort**     | Kahn’s Algorithm                    | Orders DAG tasks by dependency                    | O(V+E)     |
| **Shortest Path in DAG** | Dynamic Programming over Topo Order | Finds earliest completion time                    | O(V+E)     |
| **Longest Path in DAG**  | Modified DP                         | Finds critical path length                        | O(V+E)     |

---

## 📊 4. Results Summary

The following results were recorded in `data/results.csv` using the **MetricsRecorder** (timestamped CSV logs).

### **Per-Dataset Performance**

| Timestamp           | Dataset      | Algorithm        | Nodes | Edges | Operations | Time (ns) |
| ------------------- | ------------ | ---------------- | ----- | ----- | ---------- | --------- |
| 2025-11-03T00:26:50 | small1.json  | SCC              | 6     | 5     | 6          | 810,200   |
| 2025-11-03T00:26:50 | small1.json  | Topological Sort | 6     | 5     | 5          | 887,500   |
| 2025-11-03T00:26:50 | small1.json  | Shortest Path    | 6     | 5     | 0          | 60,800    |
| 2025-11-03T00:26:50 | small1.json  | Longest Path     | 6     | 5     | 0          | 45,700    |
| 2025-11-03T00:27:15 | medium1.json | SCC              | 12    | 12    | 12         | 920,100   |
| 2025-11-03T00:27:15 | medium1.json | Topological Sort | 12    | 12    | 9          | 919,900   |
| 2025-11-03T00:27:15 | medium1.json | Shortest Path    | 12    | 12    | 0          | 59,700    |
| 2025-11-03T00:27:15 | medium1.json | Longest Path     | 12    | 12    | 0          | 49,700    |
| 2025-11-03T00:27:33 | large1.json  | SCC              | 25    | 9     | 25         | 889,800   |
| 2025-11-03T00:27:33 | large1.json  | Topological Sort | 25    | 9     | 9          | 967,900   |
| 2025-11-03T00:27:33 | large1.json  | Shortest Path    | 25    | 9     | 0          | 60,500    |
| 2025-11-03T00:27:33 | large1.json  | Longest Path     | 25    | 9     | 0          | 53,700    |

---

## 📈 5. Analysis

### **A. SCC (Tarjan) Performance**

* Time grows **linearly** with edges (O(V+E)).
* Larger datasets (medium, large) took only microseconds longer.
* Operation counts equal the number of vertices processed.

### **B. Condensation + Topological Sort**

* Topological sorting is extremely fast and scales linearly.
* SCC condensation removes cycles → smaller DAG → faster topo sort.
* For sparse graphs, topo sort dominates total runtime.

### **C. DAG Shortest & Longest Paths**

* Both algorithms perform **in constant time per edge** after topological order.
* Very low operation counts (0–1 per edge), since they rely on precomputed order.
* Runtime mostly reflects traversal overhead.

### **D. Structural Effects**

| Structure    | Effect                                                            |
| ------------ | ----------------------------------------------------------------- |
| Dense graphs | More SCCs → higher Tarjan cost                                    |
| Sparse DAGs  | Minimal SCC compression benefit                                   |
| Mixed graphs | Balance between SCC detection and DAG-based scheduling efficiency |

### **E. Bottlenecks**

* **SCC computation** is the main cost for large graphs with dense connectivity.
* **Topo Sort + DP** are nearly instantaneous once the graph is acyclic.

---

## 📚 6. Conclusions

 **SCC Detection** (Tarjan) is essential for cleaning cyclic dependencies before planning.
 **Condensation Graph** allows working at the *component* level, simplifying scheduling.
**Topological Sort** ensures valid execution order and is lightweight.
 **DAG Shortest Path** helps compute earliest completion times.
 **DAG Longest Path** finds the **Critical Path**, key for resource allocation.
### **Practical Recommendations**

| Scenario                      | Best Technique               | Rationale                      |
| ----------------------------- | ---------------------------- | ------------------------------ |
| Many cycles / feedback loops  | Tarjan + Condensation        | Reduces redundant dependencies |
| Large but sparse DAG          | Kahn + DAG DP                | Minimal overhead               |
| Project planning / scheduling | Longest Path (Critical Path) | Identifies bottleneck tasks    |
| Quick feasibility analysis    | Topo Sort only               | Fast dependency validation     |

---


## 📄 Appendix: Example Console Run

```
=== Smart City Assignment 4 ===
Select dataset to process:
1️⃣  Small dataset
2️⃣  Medium dataset
3️⃣  Large dataset
📂 Loading dataset: data/small1.json

🔹 Running Tarjan SCC...
SCCs found: [[0,1,2], [3,4,5]]
🔹 Building Condensation Graph...
🔹 Running Topological Sort...
🔹 Running DAG Shortest Path...
🔹 Running DAG Longest Path (Critical Path)...
✅ All results logged to data/results.csv
```

