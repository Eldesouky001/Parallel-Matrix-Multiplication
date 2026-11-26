# Parallel Matrix Multiplication (Fork/Join)
A high-performance parallel matrix multiplication engine in Java utilizing the **Fork/Join framework**, **recursive task decomposition**, and **configurable granularity thresholds**.

---

## 📌 Project Overview
Matrix multiplication is a fundamental computational operation in scientific computing, graphics, and machine learning, with a standard time complexity of $O(n^3)$.

This project aims to design, implement, and benchmark both **Sequential** and **Parallel** matrix multiplication algorithms in Java. By leveraging Java's `ForkJoinPool` and divide-and-conquer task splitting, the parallel engine distributes independent matrix sub-regions across multiple CPU cores to accelerate execution.

To prevent excessive thread creation and scheduling overhead, the implementation incorporates a tunable **granularity threshold** that dynamically switches sub-tasks to sequential computation once an optimal block size is reached.

---

## 🎯 Project Objectives
- Implement a clean, object-oriented matrix representation with strict dimension validation ($A.\text{cols} == B.\text{rows}$).
- Develop a baseline single-threaded **Sequential** matrix multiplication algorithm.
- Design and implement a multi-threaded **Parallel** multiplier using Java's `ForkJoinPool` and `RecursiveAction`.
- Control task granularity using a configurable threshold to avoid task explosion and maximize CPU cache efficiency.
- Guarantee lock-free concurrency by partitioning the output matrix into disjoint regions with zero shared-state race conditions.
- Verify functional correctness across square, non-square, and edge-case matrices ($1 \times N$, $N \times 1$, identity, and zero matrices).
- Conduct credible performance benchmarks (with JVM warm-up and multiple averaged runs) to analyze execution time, speedup, and threading overhead.

---

## 🧮 Problem & Domain Overview
Matrix multiplication computes a product matrix $C = A \times B$, where $A$ is of size $M \times K$, $B$ is of size $K \times N$, and $C$ is of size $M \times N$.

### Mathematical Definition
Each entry in the resulting matrix $C$ is computed as the dot product of row $i$ from $A$ and column $j$ from $B$:
$$C[i][j] = \sum_{k=0}^{K-1} A[i][k] \cdot B[k][j]$$

### Supported Matrix Configurations & Edge Cases
| Configuration / Case | Description | Validation Goal |
| :--- | :--- | :--- |
| **Square Matrices** | $N \times N$ matrices of varying scales | Standard performance & scalability baseline |
| **Non-Square Matrices** | Arbitrary $M \times K$ and $K \times N$ dimensions | General applicability & boundary safety |
| **Vector Edge Cases** | $1 \times N$ row vectors and $N \times 1$ column vectors | Extreme aspect-ratio decomposition handling |
| **Identity & Zero Matrices** | $A \times I = A$ and $A \times 0 = 0$ | Algebraic correctness & numerical stability |
| **Invalid Dimensions** | Matrices where $A.\text{cols} \neq B.\text{rows}$ | Proper exception handling (`IllegalArgumentException`) |

---

## 🧠 Parallelization Strategy & Architecture

### 1. Sequential Baseline
The sequential multiplier iterates through rows and columns on a single thread. It serves as the ground-truth reference to validate the accuracy of parallel outputs and establish baseline execution times[cite: 2].

### 2. Fork/Join Recursive Decomposition
Using Java's `ForkJoinPool` and `RecursiveAction`, the workload is recursively split across disjoint regions (row-blocks or 2D tiles) of the output matrix $C$:
- **Fork:** Sub-tasks are split into smaller independent halves and scheduled onto worker threads.
- **Compute:** Once a sub-task's size drops at or below the threshold, it computes its assigned region directly.
- **Join:** Worker threads synchronize upon completion without locks, since no two tasks ever write to the same output cell $C[i][j]$[cite: 2].

### 3. Granularity Control (Threshold)
Spawning a separate thread task for every single cell or row creates severe scheduling and context-switching overhead[cite: 2]. A configurable `THRESHOLD` balances parallelism against overhead—ensuring tasks are fine-grained enough to keep all CPU cores busy, yet coarse enough to minimize Fork/Join management cost[cite: 2].

---

## 🏗️ OOP Design & Project Structure
The codebase separates data modeling, multiplication strategies, parallel task execution, and benchmarking into distinct, maintainable components[cite: 2]:

```text
src/
├── model/
│   └── Matrix.java                   # Matrix data structure, generators & dimension validation
├── multiplier/
│   ├── MatrixMultiplier.java         # Abstraction interface for multiplication engines
│   ├── SequentialMultiplier.java     # Single-threaded baseline implementation
│   └── ParallelMultiplier.java       # ForkJoinPool configuration & parallel execution wrapper
├── task/
│   └── MatrixMultiplyTask.java       # RecursiveAction defining split logic & threshold cutoff
├── benchmark/
│   └── BenchmarkRunner.java          # JVM warm-up, multi-run timing & speedup reporting
└── test/
    └── MatrixCorrectnessTest.java    # Edge-case & sequential-vs-parallel equivalence tests
