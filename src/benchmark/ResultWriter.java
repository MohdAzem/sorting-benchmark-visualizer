package benchmark;

import data.InputGenerator.Pattern;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Saves and loads benchmark results.
 *
 *   - printTable()        prints a size-vs-time table to the console
 *   - writeCsv()          saves every run to a CSV file (open it in Excel to make
 *                         the tables and graphs for the report)
 *   - writeEnvironment()  saves the Java version, OS and CPU info, because the
 *                         report must describe the experimental environment
 *   - readCsv()           loads a saved CSV so the chart can be shown again
 *                         without re-running the benchmark
 *
 * Owner: Hisham Abdalrahem Al-Muzaini
 */
public final class ResultWriter {

    private static final String CSV_HEADER =
            "algorithm,pattern,n,run1_ms,run2_ms,run3_ms,run4_ms,run5_ms,avg_ms,min_ms,max_ms,comparisons";

    private ResultWriter() { }

    /** Prints one table per pattern: rows = sizes, columns = algorithms, cells = average ms. */
    public static void printTable(List<BenchmarkResult> results, List<String> algorithms) {
        for (Pattern pattern : Pattern.values()) {
            List<BenchmarkResult> rows = filter(results, pattern);
            if (rows.isEmpty()) {
                continue;
            }
            System.out.println("\nAverage time (ms) - " + pattern + " input");
            System.out.printf("%12s", "n");
            for (String a : algorithms) {
                System.out.printf(" | %15s", a);
            }
            System.out.println();
            System.out.println("-".repeat(12 + algorithms.size() * 18));

            for (int n : distinctSizes(rows)) {
                System.out.printf("%,12d", n);
                for (String a : algorithms) {
                    BenchmarkResult r = find(rows, a, n);
                    String cell = (r == null) ? "skipped" : String.format(Locale.US, "%.3f", r.getAverageMs());
                    System.out.printf(" | %15s", cell);
                }
                System.out.println();
            }
        }
    }

    /** Writes every result to a CSV file (creates the folder if needed). */
    public static void writeCsv(List<BenchmarkResult> results, Path file) throws IOException {
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(file))) {
            out.println(CSV_HEADER);
            for (BenchmarkResult r : results) {
                StringBuilder line = new StringBuilder();
                line.append(r.getAlgorithm()).append(',')
                    .append(r.getPattern().name()).append(',')
                    .append(r.getSize());
                for (double t : r.getRunTimesMs()) {
                    line.append(',').append(fmt(t));
                }
                line.append(',').append(fmt(r.getAverageMs()))
                    .append(',').append(fmt(r.getMinMs()))
                    .append(',').append(fmt(r.getMaxMs()))
                    .append(',').append(r.getComparisons());
                out.println(line);
            }
        }
    }

    /** Reads a CSV written by {@link #writeCsv}. */
    public static List<BenchmarkResult> readCsv(Path file) throws IOException {
        List<BenchmarkResult> results = new ArrayList<>();
        List<String> lines = Files.readAllLines(file);
        for (int i = 1; i < lines.size(); i++) {   // skip header
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split(",");
            double[] runs = new double[Benchmark.RUNS];
            for (int k = 0; k < Benchmark.RUNS; k++) {
                runs[k] = Double.parseDouble(p[3 + k]);
            }
            results.add(new BenchmarkResult(p[0], Pattern.valueOf(p[1]),
                    Integer.parseInt(p[2]), runs, Long.parseLong(p[p.length - 1])));
        }
        return results;
    }

    /** Writes a description of the machine the benchmark ran on. */
    public static void writeEnvironment(Path file) throws IOException {
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        Runtime rt = Runtime.getRuntime();
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(file))) {
            out.println("Java version : " + System.getProperty("java.version")
                    + " (" + System.getProperty("java.vendor") + ")");
            out.println("JVM          : " + System.getProperty("java.vm.name"));
            out.println("OS           : " + System.getProperty("os.name") + " "
                    + System.getProperty("os.version") + " (" + System.getProperty("os.arch") + ")");
            out.println("CPU cores    : " + rt.availableProcessors());
            out.println("Max heap     : " + (rt.maxMemory() / (1024 * 1024)) + " MB");
            out.println("Timer        : System.nanoTime(), " + Benchmark.RUNS + " runs per size, average reported");
        }
    }

    // ---- small helpers -------------------------------------------------

    private static String fmt(double v) {
        return String.format(Locale.US, "%.4f", v);
    }

    private static List<BenchmarkResult> filter(List<BenchmarkResult> results, Pattern pattern) {
        List<BenchmarkResult> out = new ArrayList<>();
        for (BenchmarkResult r : results) {
            if (r.getPattern() == pattern) {
                out.add(r);
            }
        }
        return out;
    }

    private static List<Integer> distinctSizes(List<BenchmarkResult> rows) {
        List<Integer> sizes = new ArrayList<>();
        for (BenchmarkResult r : rows) {
            if (!sizes.contains(r.getSize())) {
                sizes.add(r.getSize());
            }
        }
        sizes.sort(null);
        return sizes;
    }

    private static BenchmarkResult find(List<BenchmarkResult> rows, String algorithm, int n) {
        for (BenchmarkResult r : rows) {
            if (r.getAlgorithm().equals(algorithm) && r.getSize() == n) {
                return r;
            }
        }
        return null;
    }
}
