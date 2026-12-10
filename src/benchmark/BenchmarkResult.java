package benchmark;

import data.InputGenerator.Pattern;

/**
 * One row of benchmark results: one algorithm, on one input pattern, at one
 * input size, timed {@link Benchmark#RUNS} times.
 *
 * Owner: Hisham Abdalrahem Al-Muzaini
 */
public final class BenchmarkResult {

    private final String algorithm;
    private final Pattern pattern;
    private final int size;
    private final double[] runTimesMs;   // one entry per timed run
    private final long comparisons;      // counted in a separate, untimed run

    public BenchmarkResult(String algorithm, Pattern pattern, int size,
                           double[] runTimesMs, long comparisons) {
        this.algorithm = algorithm;
        this.pattern = pattern;
        this.size = size;
        this.runTimesMs = runTimesMs.clone();
        this.comparisons = comparisons;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public Pattern getPattern() {
        return pattern;
    }

    public int getSize() {
        return size;
    }

    public double[] getRunTimesMs() {
        return runTimesMs.clone();
    }

    public long getComparisons() {
        return comparisons;
    }

    /** Average of all runs, in milliseconds. */
    public double getAverageMs() {
        double sum = 0;
        for (double t : runTimesMs) {
            sum += t;
        }
        return sum / runTimesMs.length;
    }

    /** Fastest run, in milliseconds. */
    public double getMinMs() {
        double min = Double.MAX_VALUE;
        for (double t : runTimesMs) {
            min = Math.min(min, t);
        }
        return min;
    }

    /** Slowest run, in milliseconds. */
    public double getMaxMs() {
        double max = 0;
        for (double t : runTimesMs) {
            max = Math.max(max, t);
        }
        return max;
    }
}
