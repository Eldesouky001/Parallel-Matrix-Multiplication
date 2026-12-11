# Parallel Matrix Multiplication (Fork/Join)
A high-performance parallel matrix multiplication engine in Java utilizing the **Fork/Join framework**, **recursive row-range task decomposition**, **configurable granularity thresholds**, and a **Swing benchmarking UI**.

---

## Project Overview
Matrix multiplication is a core operation in scientific computing, graphics, and machine learning, with a standard time complexity of $O(M \cdot K \cdot N)$ (or $O(n^3)$ for square matrices).

This project implements and benchmarks both **Sequential** and **Parallel** matrix multiplication in Java. Using `ForkJoinPool` and divide-and-conquer task splitting, the parallel engine distributes row ranges across worker threads while using a configurable **threshold** to stop splitting small sub-tasks and avoid excessive scheduling overhead.

---

## Project Objectives
- Implement a clean, object-oriented `Matrix` model with strict dimension validation (`A.cols == B.rows`).
- Implement a baseline single-threaded `SequentialMultiplier`.
- Implement a multi-threaded `ParallelMultiplier` backed by `ForkJoinPool` and `MatrixMultiplyTask` (`RecursiveAction`).
- Control task granularity with a configurable `threshold` to balance concurrency against task-creation overhead.
- Avoid shared-state race conditions by assigning disjoint row ranges `[startRow, endRow)` to sub-tasks writing into a pre-allocated result matrix.
- Verify correctness across square, non-square, vector, identity, zero, and invalid inputs.
- Measure and compare execution time (using JVM warm-up and average runtimes across multiple runs) and speedup via `BenchmarkRunner` and `MatrixBenchmarkUI`.

---

## Problem & Domain Overview
Given matrix $A$ of size $M \times K$ and matrix $B$ of size $K \times N$, their product is matrix $C = A \times B$ of size $M \times N$:

$$C[i][j] = \sum_{k=0}^{K-1} A[i][k] \cdot B[k][j]$$

| Configuration / Case | Description | Validation Goal |
| :--- | :--- | :--- |
| **Square Matrices** | $N \times N$ matrices across multiple sizes | Baseline scaling and speedup comparison |
| **Non-Square Matrices** | General $M \times K$ and $K \times N$ dimensions | Dimension compatibility and boundary checks |
| **Vector Edge Cases** | $1 \times N$ row vectors and $N \times 1$ column vectors | Dot product and outer product accuracy |
| **Identity & Zero Matrices** | $A \times I = A$, $I \times A = A$, $A \times 0 = 0$ | Algebraic correctness |
| **Invalid Inputs** | `null` matrices, mismatched dimensions, non-positive `threshold` / `parallelism` | Proper `IllegalArgumentException` handling |

---

## Parallelization Strategy & Architecture
1. **Sequential Baseline (`SequentialMultiplier`):** Computes `C[i][j]` directly on a single thread and acts as the correctness reference and speedup baseline (`1.00x`).
2. **Fork/Join Decomposition (`ParallelMultiplier` & `MatrixMultiplyTask`):** Splits row ranges `[startRow, endRow)` recursively via `invokeAll(left, right)` until `endRow - startRow <= threshold`, then computes that slice directly. Disjoint row ranges prevent write conflicts on `result`.
3. **Threshold Tuning:** A very small threshold increases task-splitting overhead, while a very large threshold limits parallelism. Tuning `threshold` helps find the sweet spot for a given matrix size and core count.
4. **Benchmarking & GUI (`BenchmarkRunner`, `BenchmarkResult`, `MatrixBenchmarkUI`):** Runs warm-up iterations followed by multiple measured runs, calculates the **average (mean)** execution time in milliseconds, computes speedup (`Sequential Time / Parallel Time`), and displays results in a Swing UI using `SwingWorker` so the interface stays responsive.

---

## Project Structure
```text
src/
├── model/
│   └── Matrix.java                 # Matrix representation, generators, equality & validation
├── multiplier/
│   ├── MatrixMultiplier.java       # Common interface for matrix multiplication strategies
│   ├── SequentialMultiplier.java   # Single-threaded baseline implementation
│   ├── ParallelMultiplier.java     # ForkJoinPool setup and parallel execution entry point
│   └── MatrixMultiplyTask.java     # RecursiveAction splitting row ranges by threshold
├── benchmark/
│   ├── BenchmarkResult.java        # Immutable data model for a single benchmark row
│   └── BenchmarkRunner.java        # Warm-up, average timing, speedup calculation & CLI runner
├── ui/
│   └── MatrixBenchmarkUI.java      # Swing graphical interface for running benchmarks
└── test/
    ├── MatrixTest.java             # Unit tests for Matrix operations and validation
    └── ParallelMultiplierTest.java # Correctness, edge-case, race, and benchmark checks
```

---

## Bonus Features
- **Interactive Swing Benchmarking UI (`MatrixBenchmarkUI`):** Allows configuring matrix dimensions ($M \times K$ and $K \times N$), granularity threshold, thread counts, and measured runs dynamically, executing benchmarks asynchronously via `SwingWorker` without freezing the interface.
- **Automated Multi-Configuration CLI Benchmark (`BenchmarkRunner`):** Evaluates multiple matrix scales ($200 \times 200$, $400 \times 400$, $800 \times 800$), thread levels, and threshold sensitivity with JVM warm-up and averaged timings.
- **Comprehensive Edge-Case & Race-Condition Test Suite (`ParallelMultiplierTest`):** Stress-tests concurrency safety across 200 repeated runs on shared and fresh multiplier instances alongside algebraic edge cases.

---

## How to Build and Run
1. **Compile all Java sources** from the project root directory:
   ```bash
   javac -d out src/model/*.java src/multiplier/*.java src/benchmark/*.java src/ui/*.java src/test/*.java
   ```
2. **Run unit and correctness tests:**
   ```bash
   java -cp out test.MatrixTest
   java -cp out test.ParallelMultiplierTest
   ```
3. **Run the console benchmark:**
   ```bash
   java -cp out benchmark.BenchmarkRunner
   ```
4. **Launch the Swing Benchmark GUI:**
   ```bash
   java -cp out ui.MatrixBenchmarkUI
   ```