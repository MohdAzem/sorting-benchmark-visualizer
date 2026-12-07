package data;

import java.util.Random;

/**
 * Creates the test arrays used by the benchmark, the visualizer and the tests.
 *
 * Every array is a PERMUTATION of 1..n (each value appears once), arranged in
 * one of four patterns. These patterns are what make the best, average and
 * worst cases of each algorithm appear:
 *
 *   SORTED         1 2 3 4 5 ...   Insertion best case O(n), Quick Sort worst case O(n^2)
 *   REVERSED       ... 5 4 3 2 1   Insertion worst case O(n^2), Quick Sort worst case
 *   RANDOM         3 1 5 2 4 ...   the average case for every algorithm
 *   NEARLY_SORTED  1 2 4 3 5 ...   sorted, then ~5% of elements swapped with a close
 *                                  neighbour (realistic "almost in order" data)
 *
 * A fixed SEED makes the arrays reproducible: the same seed always gives the
 * same "random" array, so every algorithm is timed on exactly the same input
 * and the experiment can be repeated.
 *
 * Owner: Mohammad Waleed Alghais
 */
public final class InputGenerator {

    /** The input patterns used in the experiments. */
    public enum Pattern {
        RANDOM("Random"),
        SORTED("Sorted"),
        REVERSED("Reversed"),
        NEARLY_SORTED("Nearly sorted");

        private final String label;

        Pattern(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /** Default seed so results are reproducible. */
    public static final long DEFAULT_SEED = 270L;

    /** How far (in positions) a "nearly sorted" swap may move an element. */
    private static final int NEARLY_SORTED_DISTANCE = 10;

    private InputGenerator() { }   // utility class: no objects needed

    /** Generates an array of size n with the given pattern, using the default seed. */
    public static int[] generate(int n, Pattern pattern) {
        return generate(n, pattern, DEFAULT_SEED);
    }

    /** Generates an array of size n with the given pattern and seed. */
    public static int[] generate(int n, Pattern pattern, long seed) {
        if (n < 0) {
            throw new IllegalArgumentException("Size must be >= 0, got " + n);
        }
        Random random = new Random(seed);
        int[] a = sortedArray(n);

        switch (pattern) {
            case SORTED:
                break;
            case REVERSED:
                reverse(a);
                break;
            case RANDOM:
                shuffle(a, random);
                break;
            case NEARLY_SORTED:
                nearlySort(a, random);
                break;
            default:
                throw new IllegalArgumentException("Unknown pattern " + pattern);
        }
        return a;
    }

    /** Returns 1, 2, ..., n. */
    private static int[] sortedArray(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = i + 1;
        }
        return a;
    }

    private static void reverse(int[] a) {
        for (int i = 0, j = a.length - 1; i < j; i++, j--) {
            swap(a, i, j);
        }
    }

    /** Fisher-Yates shuffle: every permutation is equally likely, O(n). */
    private static void shuffle(int[] a, Random random) {
        for (int i = a.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);   // 0 <= j <= i
            swap(a, i, j);
        }
    }

    /** Swaps about 5% of the elements with a neighbour at most 10 positions away. */
    private static void nearlySort(int[] a, Random random) {
        int n = a.length;
        if (n < 2) {
            return;
        }
        int swaps = Math.max(1, n / 20);   // 5%
        for (int s = 0; s < swaps; s++) {
            int i = random.nextInt(n);
            int j = Math.min(n - 1, i + 1 + random.nextInt(NEARLY_SORTED_DISTANCE));
            swap(a, i, j);
        }
    }

    private static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }
}
