import algorithms.SortAlgorithm;
import algorithms.SortListener;
import data.InputGenerator;
import data.InputGenerator.Pattern;

import java.util.Arrays;
import java.util.Random;

/**
 * Correctness tests for all four sorting algorithms.
 *
 * Every algorithm must give EXACTLY the same result as Java's built-in
 * Arrays.sort() (our "trusted reference") on:
 *   - edge cases: empty, 1 element, 2 elements, all equal, duplicates, negatives
 *   - every input pattern (random, sorted, reversed, nearly sorted)
 *   - many random arrays with different seeds and sizes
 *   - a large sorted array (checks Quick Sort does not overflow the stack)
 *
 * Plain Java with no JUnit, so it runs anywhere with:  java -cp out SortTest
 * Exit code is 0 if everything passes, 1 if anything fails.
 *
 * Owner: Mohammad Waleed Alghais
 */
public class SortTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("Running correctness tests...\n");

        for (SortAlgorithm algorithm : SortAlgorithm.all()) {
            System.out.println("== " + algorithm.getName() + " ==");

            // Edge cases
            check(algorithm, "empty array", new int[] {});
            check(algorithm, "one element", new int[] {42});
            check(algorithm, "two elements, sorted", new int[] {1, 2});
            check(algorithm, "two elements, reversed", new int[] {2, 1});
            check(algorithm, "all equal", new int[] {7, 7, 7, 7, 7, 7});
            check(algorithm, "duplicates", new int[] {5, 3, 5, 1, 3, 5, 1, 1});
            check(algorithm, "negatives and zero", new int[] {-3, 0, -1, 8, -7, 2, 0});
            check(algorithm, "extreme values",
                    new int[] {Integer.MAX_VALUE, Integer.MIN_VALUE, 0, -1, 1});

            // Every input pattern
            for (Pattern pattern : Pattern.values()) {
                check(algorithm, pattern + " (n=1000)", InputGenerator.generate(1_000, pattern));
            }

            // Many random arrays, including duplicates
            Random random = new Random(1);
            boolean allOk = true;
            for (int t = 0; t < 200; t++) {
                int n = random.nextInt(300);
                int[] a = new int[n];
                for (int i = 0; i < n; i++) {
                    a[i] = random.nextInt(50) - 25;   // small range => many duplicates
                }
                allOk &= sortsCorrectly(algorithm, a);
            }
            report(allOk, "200 random arrays with duplicates");

            // Large sorted input: Quick Sort's worst case must not overflow the stack
            check(algorithm, "large sorted (n=50,000)", InputGenerator.generate(50_000, Pattern.SORTED));

            // The listener must not change the result
            check(algorithm, "with a listener attached", InputGenerator.generate(500, Pattern.RANDOM), true);

            System.out.println();
        }

        System.out.println("Passed: " + passed + "   Failed: " + failed);
        System.out.println(failed == 0 ? "ALL TESTS PASSED" : "SOME TESTS FAILED");
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void check(SortAlgorithm algorithm, String name, int[] input) {
        check(algorithm, name, input, false);
    }

    private static void check(SortAlgorithm algorithm, String name, int[] input, boolean withListener) {
        boolean ok;
        try {
            ok = withListener ? sortsCorrectlyWithListener(algorithm, input)
                              : sortsCorrectly(algorithm, input);
        } catch (Throwable e) {          // e.g. StackOverflowError
            ok = false;
            name += " -> threw " + e.getClass().getSimpleName();
        }
        report(ok, name);
    }

    /** Sorts a copy with the algorithm and compares it with Arrays.sort. */
    private static boolean sortsCorrectly(SortAlgorithm algorithm, int[] input) {
        int[] expected = input.clone();
        Arrays.sort(expected);
        int[] actual = input.clone();
        algorithm.sort(actual);
        return Arrays.equals(expected, actual);
    }

    /** Same, but with a listener that counts events, to make sure listeners are harmless. */
    private static boolean sortsCorrectlyWithListener(SortAlgorithm algorithm, int[] input) {
        int[] expected = input.clone();
        Arrays.sort(expected);
        int[] actual = input.clone();
        int[] events = {0};
        algorithm.sort(actual, new SortListener() {
            @Override
            public void onCompare(int i, int j) {
                events[0]++;
            }
        });
        return Arrays.equals(expected, actual) && events[0] > 0;
    }

    private static void report(boolean ok, String name) {
        if (ok) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name);
        }
    }
}
