import algorithms.SortAlgorithm;
import benchmark.Benchmark;
import benchmark.BenchmarkResult;
import benchmark.ResultWriter;
import data.InputGenerator.Pattern;
import visualizer.ChartPanel;
import visualizer.SortVisualizer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Entry point of the Sorting Algorithm Benchmark Visualizer.
 *
 * Shows a console menu that connects all the parts of the project:
 *   1. Visualizer        -> visualizer.SortVisualizer   (Alshatti)
 *   2/3. Benchmark       -> benchmark.Benchmark         (Hisham)
 *   4. Correctness tests -> SortTest                    (Alghais)
 *   5. Chart             -> visualizer.ChartPanel       (Mohammad)
 *
 * Can also be started with an argument to skip the menu, e.g.
 *     java -cp out Main visualize
 *     java -cp out Main benchmark-quick
 *     java -cp out Main benchmark-full
 *
 * Owner: Mohammad Atef Azem
 */
public class Main {

    private static final Path RESULTS_CSV = Path.of("results", "benchmark_results.csv");
    private static final Path ENVIRONMENT_TXT = Path.of("results", "environment.txt");

    /** Above this average time (ms) for one size, larger sizes are skipped. */
    private static final double TIME_LIMIT_MS = 1_000;

    public static void main(String[] args) {
        if (args.length > 0) {
            runCommand(args[0]);
            return;
        }

        Scanner in = new Scanner(System.in);
        while (true) {
            printMenu();
            String choice = in.hasNextLine() ? in.nextLine().trim() : "0";
            switch (choice) {
                case "1" -> runCommand("visualize");
                case "2" -> runCommand("benchmark-quick");
                case "3" -> runCommand("benchmark-full");
                case "4" -> runCommand("test");
                case "5" -> runCommand("chart");
                case "6" -> printAlgorithms();
                case "0" -> {
                    System.out.println("Bye!");
                    System.exit(0);
                }
                default -> System.out.println("Please enter a number from the menu.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=========================================");
        System.out.println("  Sorting Algorithm Benchmark Visualizer");
        System.out.println("  CCS 270 - Data Structures & Algorithms");
        System.out.println("=========================================");
        System.out.println("  1. Open the visualizer");
        System.out.println("  2. Run quick benchmark   (up to 20k, ~30 s)");
        System.out.println("  3. Run full benchmark    (up to 1M, a few minutes)");
        System.out.println("  4. Run correctness tests");
        System.out.println("  5. Show chart of saved results");
        System.out.println("  6. Show algorithm complexities");
        System.out.println("  0. Exit");
        System.out.print("Choose: ");
    }

    private static void runCommand(String command) {
        switch (command) {
            case "visualize" -> {
                SortVisualizer.open();
                System.out.println("Visualizer opened in a new window.");
            }
            case "benchmark-quick" -> runBenchmark(Benchmark.QUICK_SIZES);
            case "benchmark-full" -> runBenchmark(Benchmark.FULL_SIZES);
            case "test" -> runTests();
            case "chart" -> showSavedChart();
            default -> System.out.println("Unknown command: " + command
                    + " (use visualize, benchmark-quick, benchmark-full, test, chart)");
        }
    }

    private static void runBenchmark(int[] sizes) {
        System.out.println("Sizes: " + Arrays.toString(sizes) + ", " + Benchmark.RUNS + " runs each");
        long start = System.currentTimeMillis();

        List<SortAlgorithm> algorithms = SortAlgorithm.all();
        Benchmark benchmark = new Benchmark(sizes, TIME_LIMIT_MS);
        List<BenchmarkResult> results = benchmark.run(algorithms, List.of(Pattern.values()));

        List<String> names = new ArrayList<>();
        for (SortAlgorithm a : algorithms) {
            names.add(a.getName());
        }
        ResultWriter.printTable(results, names);

        try {
            ResultWriter.writeCsv(results, RESULTS_CSV);
            ResultWriter.writeEnvironment(ENVIRONMENT_TXT);
            System.out.println("\nSaved " + RESULTS_CSV + " and " + ENVIRONMENT_TXT);
        } catch (IOException e) {
            System.out.println("Could not save results: " + e.getMessage());
        }
        System.out.printf("Finished in %.1f s%n", (System.currentTimeMillis() - start) / 1000.0);

        ChartPanel.show(results);
    }

    private static void showSavedChart() {
        if (!Files.exists(RESULTS_CSV)) {
            System.out.println("No saved results yet - run a benchmark first (option 2 or 3).");
            return;
        }
        try {
            ChartPanel.show(ResultWriter.readCsv(RESULTS_CSV));
            System.out.println("Chart opened in a new window.");
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not read " + RESULTS_CSV + ": " + e.getMessage());
        }
    }

    /** Runs SortTest without letting its System.exit() close the whole program. */
    private static void runTests() {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                    "-cp", System.getProperty("java.class.path"), "SortTest");
            pb.inheritIO();
            pb.start().waitFor();
        } catch (IOException e) {
            System.out.println("Could not start tests: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void printAlgorithms() {
        System.out.println();
        for (SortAlgorithm a : SortAlgorithm.all()) {
            System.out.printf("%-15s Time: %-52s Space: %s%n",
                    a.getName(), a.getTimeComplexity(), a.getSpaceComplexity());
        }
    }
}
