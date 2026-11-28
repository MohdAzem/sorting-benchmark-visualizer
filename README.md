# Sorting Algorithm Benchmark Visualizer

CCS 270 – Data Structures and Algorithms · Fall 2026 · Abdullah Al Salem University

A Java desktop app that **visualizes** and **benchmarks** four sorting algorithms covered in CCS 270: Insertion Sort, Merge Sort, Quick Sort and Heap Sort. It compares their running times on best-, average- and worst-case inputs, and checks the measured growth against the Big-O analysis.

## Features

- **Visualizer**: watch any algorithm sort an array as animated bars. You can pick the input pattern, size and speed, and the window shows live comparison and swap counts.
- **Benchmark**: times every algorithm on 4 input patterns and sizes from 1,000 to 1,000,000. It does 5 timed runs per size and reports the average.
- **Results**: prints a size-vs-time table, saves a CSV for Excel, and draws a chart in the app. The chart has a log-log view where the slope shows the growth rate.
- **Tests**: checks all 4 algorithms against Java's `Arrays.sort()` on 60 test cases, including edge cases.

## Requirements

- **JDK 17 or newer** (tested on JDK 21 and 26)
- No external libraries. The GUI uses Swing, which comes with Java.

## How to run

**Windows** (in the project folder):
```
run.bat
```
**macOS / Linux:**
```
./run.sh
```
These scripts compile everything into `out/` and open the menu:

```
  1. Open the visualizer
  2. Run quick benchmark   (up to 20k, ~30 s)
  3. Run full benchmark    (up to 1M, a few minutes)
  4. Run correctness tests
  5. Show chart of saved results
  6. Show algorithm complexities
```

You can skip the menu with an argument: `run.bat visualize`, `run.bat benchmark-full`, `run.bat test`, `run.bat chart`.

**VS Code:** open the folder, open `src/Main.java`, and click **Run** above `main`. The `.vscode/settings.json` file already tells VS Code that `src/` and `test/` hold the source code.

**Manual:**
```
javac -d out src/*.java src/*/*.java test/*.java
java -cp out Main
```

## Project structure

```
src/
├── Main.java                  console menu, connects all parts
├── algorithms/
│   ├── SortAlgorithm.java     interface implemented by every sort
│   ├── SortListener.java      step callbacks (compare / swap / write ...)
│   ├── InsertionSort.java
│   ├── MergeSort.java
│   ├── QuickSort.java
│   └── HeapSort.java
├── data/
│   └── InputGenerator.java    random / sorted / reversed / nearly-sorted arrays
├── benchmark/
│   ├── Benchmark.java         timing: warm-up, 5 runs, averages, size cut-off
│   ├── BenchmarkResult.java   one row of results
│   └── ResultWriter.java      console table, CSV, environment info
└── visualizer/
    ├── SortVisualizer.java    visualizer window + animation thread
    ├── BarPanel.java          draws the bars
    └── ChartPanel.java        size-vs-time line chart
test/
└── SortTest.java              correctness tests
results/                       benchmark output (created when you run a benchmark)
```

## Algorithms

| Algorithm | Best | Average | Worst | Space | Stable |
|---|---|---|---|---|---|
| Insertion Sort | O(n) | O(n²) | O(n²) | O(1) | Yes |
| Merge Sort | O(n log n) | O(n log n) | O(n log n) | O(n) | Yes |
| Quick Sort (last-element pivot) | O(n log n) | O(n log n) | O(n²) | O(log n) | No |
| Heap Sort | O(n log n) | O(n log n) | O(n log n) | O(1) | No |

**Design notes**
- Quick Sort uses the last element as its pivot on purpose, so sorted, reversed and nearly-sorted inputs show the O(n²) worst case. It recurses into the smaller partition and loops on the larger one. That keeps the stack depth at O(log n), so it never throws `StackOverflowError`, even in the worst case.
- Merge Sort allocates its temporary array once and reuses it for every merge.
- Heap Sort uses an iterative `siftDown`, so it truly runs in O(1) extra space.
- Every algorithm reports its steps through `SortListener`. The visualizer animates them, and the benchmark passes an empty listener so timing isn't affected.

## Benchmark method

- **Input size n** is the number of `int` elements. Each array is a permutation of 1..n generated with a fixed seed (270), so every run is reproducible.
- **Input patterns** are random, sorted, reversed, and nearly sorted (5% of elements swapped with a neighbour up to 10 positions away).
- **Timing** uses `System.nanoTime()` around the sort call only. Copying the input and checking the result happen outside the timed region.
- **Repetitions**: each run sorts a fresh copy of the same input, 5 runs per (algorithm, pattern, size), and the average is reported.
- **Warm-up**: each algorithm runs for about 1 second before timing starts, so Java's JIT compiler has already optimised it. Each measurement also starts with one untimed run and a `System.gc()` call.
- **Operation count**: one extra untimed run counts the comparisons, so they can be compared with the theory.
- **Cut-off**: if a size averages more than 1 second, larger sizes for that algorithm/pattern are skipped. This only happens in the O(n²) cases.

Running a benchmark writes `results/benchmark_results.csv` (every run, average, min, max and comparisons) and `results/environment.txt` (Java version, OS and CPU cores).

## Team

| Member | ID | Files |
|---|---|---|
| Mohammad Atef Azem | 2241100862 | `Main`, `SortAlgorithm`, `SortListener`, `InsertionSort`, `ChartPanel`, README |
| Hisham Abdalrahem Al-Muzaini | 2241100883 | `MergeSort`, `Benchmark`, `BenchmarkResult`, `ResultWriter` |
| Mohammad Waleed Alghais | 2231149420 | `QuickSort`, `InputGenerator`, `SortTest` |
| Abdullah Salah Alshatti | 2231159192 | `HeapSort`, `SortVisualizer`, `BarPanel` |

Instructor: Dr. Khaled Jamal Rabeea
