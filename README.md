# Smart Disaster Relief Resource Allocation System

A Java desktop and CLI application developed for Design and Analysis of Algorithms (DAA) that models and compares **Priority-Based Greedy** and **0/1 Knapsack Dynamic Programming** strategies for allocating limited relief supplies across disaster-affected areas.

---

## Overview

During disasters (Flood, Earthquake, Cyclone, Fire, Landslide), relief coordinators must distribute limited **Food**, **Water**, **Medicine**, and **Tents** across multiple affected zones. This system scores each area by urgency and compares two allocation approaches across execution time, heap memory usage, operation counts, and resource utilization.

### Priority Scoring Formula

Each area's priority score is computed in `Area.getPriorityScore()` as:

```text
Priority Score = (SeverityValue * 150) + (Population / 10) + (TotalDemand / 2)
```

- **SeverityValue**: `High = 3`, `Medium = 2`, `Low = 1`
- **TotalDemand**: `foodDemand + waterDemand + medicineDemand + tentsDemand`

---

## Algorithms Compared

| Metric | Priority-Based Greedy (`GreedyAllocator`) | 0/1 Knapsack DP (`DPAllocator`) |
| :--- | :--- | :--- |
| **Strategy** | Merge-sorts areas by priority descending and allocates each resource greedily (`Math.min(demand, available)`), supporting partial allocations | Solves 0/1 Knapsack with item weight = total demand, item value = priority score, and capacity $W = \text{total available resources}$ (capped at `100,000`), then distributes supplies to selected areas |
| **Time Complexity** | $O(N \log N)$ | $O(N \times W)$ |
| **Space Complexity** | $O(1)$ *(reported auxiliary)* | $O(N \times W)$ |

---

## Project Structure

```text
.
├── run.sh                   # Build and launch script (GUI or CLI test)
├── project_report.md        # Detailed DAA project report and analysis
├── results.csv              # Exported benchmark runs (Power BI compatible)
├── results.xlsx             # Excel workbook of benchmark data
└── src/
    ├── Area.java            # Area model, total demand, and priority scoring
    ├── AllocationResult.java# Per-area allocation breakdown and performance metrics
    ├── GreedyAllocator.java # Priority-based Greedy algorithm with Merge Sort
    ├── DPAllocator.java     # 0/1 Knapsack Dynamic Programming allocator
    ├── DisasterReliefApp.java# Swing desktop GUI for interactive simulations
    ├── ModernChartPanel.java# Custom 2x2 dark-theme metric comparison chart panel
    ├── CSVExporter.java     # Appends comparison metrics to results.csv
    └── AlgorithmTest.java   # CLI test harness with a sample Flood scenario
```

---

## Prerequisites

- **Java Development Kit (JDK) 17 or higher** (`javac` and `java` available on `PATH`)

---

## Getting Started

Make the launch script executable if needed (`chmod +x run.sh`), then run either the GUI or the CLI test harness:

### Launch the Desktop GUI
```bash
./run.sh
```
1. Choose a **Disaster Type** (auto-fills preset defaults), **Number of Areas**, **Total Affected People**, available resource quantities, and **Severity Level**.
2. Click **COMPARE ALGORITHMS** to generate affected areas and run both allocators side by side.
3. Click **EXPORT CSV** to append the run's metrics to `results.csv`.

### Run the CLI Test Harness
```bash
./run.sh test
```
Compiles all sources into `bin/`, executes `AlgorithmTest` on a 5-area severe flood scenario, prints allocation details and metrics to stdout, and appends the test run to `results.csv`.

---

## CSV Output Schema (`results.csv`)

Each exported simulation appends two rows (`Greedy` and `Dynamic Programming`) with the following columns:

```text
DisasterType,Severity,AffectedPopulation,Algorithm,ExecutionTime,MemoryUsage,Operations,TimeComplexity,SpaceComplexity,ResourceUtilization,Winner
```

- `ExecutionTime`: nanoseconds
- `MemoryUsage`: bytes
- `ResourceUtilization`: percentage of total available resources allocated
- `Winner`: `Dynamic Programming (Optimal)`, `Greedy (Optimal)`, or `Greedy (Fastest)` (on utilization ties)
