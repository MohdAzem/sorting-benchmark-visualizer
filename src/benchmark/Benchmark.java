package benchmark;

import algorithms.SortAlgorithm;
import algorithms.SortListener;
import data.InputGenerator;
import data.InputGenerator.Pattern;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Measures how long each sorting algorithm takes for increasing input sizes.
 *
 * Method (what the project description asks for):
 *   - Input size n = number of int elements in the array.
 *   - For each (algorithm, pattern, size) the SAME input array is sorted
 *     {@link #RUNS} = 5 times; each run sorts a fresh copy, timed with
 *     System.nanoTime(), and the average is reported.
 *   - Copying the input and checking the result happen OUTSIDE the timed
 *     region, so only the sort itself is measured.
 *   - Before measuring, every algorithm is "warmed up" with untimed runs so
 *     Java's JIT compiler has already compiled the code to machine code.
 *     Without this, the first sizes look artificially slow. Each measurement
 *     also starts with one untimed run and a System.gc() call to reduce noise.
 *   - One extra untimed run counts the number of comparisons, which can be
 *     compared directly with the theory (about n^2/4 for Insertion Sort on
 *     random input, about n log2 n for Merge Sort, ...).
 *
 * Time limit: O(n^2) cases get very slow for large n (Insertion Sort on
 * 1,000,000 random elements would take minutes). If the average time for a
 * size goes above {@code timeLimitMs}, the larger sizes are skipped for that
 * (algorithm, pattern) pair. Skipping is itself evidence of quadratic growth.
 *
 * Owner: Hisham Abdalrahem Al-Muzaini
 */
public class Benchmark {

    /** Number of timed runs per (algorithm, pattern, size). */
    public static final int RUNS = 5;

    /** Sizes for the quick benchmark (about 30 seconds). */
    public static final int[] QUICK_SIZES = {1_000, 2_000, 5_000, 10_000, 20_000};

    /** Sizes for the full benchmark used in the report (a few minutes). */
    public static final int[] FULL_SIZES = {
        1_000, 2_000, 5_000, 10_000, 20_000, 50_000,
        100_000, 200_000, 500_000, 1_000_000
    };

    private final int[] sizes;
    private final double timeLimitMs;

    /**
     * @param sizes        input sizes to test, in increasing order
     * @param timeLimitMs  if a size's average time exceeds this, larger sizes are skipped
     */
    public Benchmark(int[] sizes, double timeLimitMs) {
        this.sizes = sizes.clone();
        this.timeLimitMs = timeLimitMs;
    }

    /** Runs every algorithm on every pattern and returns all results. */
    public List<BenchmarkResult> run(List<SortAlgorithm> algorithms, List<Pattern> patterns) {
        warmUp(algorithms);

        List<BenchmarkResult> results = new ArrayList<>();
        for (Pattern pattern : patterns) {
            System.out.println("\n== Pattern: " + pattern + " ==");
            for (SortAlgorithm algorithm : algorithms) {
                for (int n : sizes) {
                    BenchmarkResult r = measure(algorithm, pattern, n);
                    results.add(r);
                    System.out.printf("  %-15s n=%,10d   avg %10.3f ms%n",
                            algorithm.getName(), n, r.getAverageMs());

                    if (r.getAverageMs() > timeLimitMs) {
                        System.out.printf("  %-15s larger sizes skipped (over %.0f ms)%n",
                                algorithm.getName(), timeLimitMs);
                        break;
                    }
                }
            }
        }
        return results;
    }

    /** Times one algorithm on one pattern and size, RUNS times. */
    public BenchmarkResult measure(SortAlgorithm algorithm, Pattern pattern, int n) {
        int[] input = InputGenerator.generate(n, pattern);
        double[] times = new double[RUNS];

        // One untimed run first (warms the caches for this size), then ask the
        // garbage collector to clean up now, so it is less likely to interrupt a timed run.
        algorithm.sort(Arrays.copyOf(input, n));
        System.gc();

        for (int run = 0; run < RUNS; run++) {
            int[] copy = Arrays.copyOf(input, n);   // not timed

            long start = System.nanoTime();
            algorithm.sort(copy);
            long end = System.nanoTime();

            times[run] = (end - start) / 1_000_000.0;   // nanoseconds -> milliseconds

            if (!isSorted(copy)) {                     // not timed
                throw new IllegalStateException(algorithm.getName()
                        + " produced an unsorted array (n=" + n + ", " + pattern + ")");
            }
        }

        long comparisons = countComparisons(algorithm, input);
        return new BenchmarkResult(algorithm.getName(), pattern, n, times, comparisons);
    }

    /**
     * Runs each algorithm repeatedly for about one second on medium arrays,
     * so the JIT compiler has fully optimised it before any timing starts.
     */
    private void warmUp(List<SortAlgorithm> algorithms) {
        System.out.print("Warming up the JVM");
        for (SortAlgorithm algorithm : algorithms) {
            long end = System.nanoTime() + 1_000_000_000L;   // ~1 second per algorithm
            long seed = 0;
            while (System.nanoTime() < end) {
                algorithm.sort(InputGenerator.generate(5_000, Pattern.RANDOM, seed++));
                algorithm.sort(InputGenerator.generate(5_000, Pattern.NEARLY_SORTED, seed++));
                // Also warm up with the counting listener. Otherwise the JIT first optimises
                // for "listener is always NONE", then has to throw that code away the first
                // time countComparisons() runs - which made some timings jump randomly.
                countComparisons(algorithm, InputGenerator.generate(5_000, Pattern.RANDOM, seed++));
            }
            System.out.print(".");
        }
        System.out.println(" done");
    }

    /** Sorts a copy of input with a listener that counts comparisons. */
    private long countComparisons(SortAlgorithm algorithm, int[] input) {
        long[] count = {0};   // array so the anonymous class can modify it
        SortListener counter = new SortListener() {
            @Override
            public void onCompare(int i, int j) {
                count[0]++;
            }
        };
        algorithm.sort(Arrays.copyOf(input, input.length), counter);
        return count[0];
    }

    /** True if a is in non-decreasing order. O(n). */
    public static boolean isSorted(int[] a) {
        for (int i = 1; i < a.length; i++) {
            if (a[i - 1] > a[i]) {
                return false;
            }
        }
        return true;
    }
}
