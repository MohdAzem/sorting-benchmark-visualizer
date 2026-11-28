package algorithms;

import java.util.List;

/**
 * Common interface for every sorting algorithm in the project.
 *
 * Because all four sorts implement this one interface, the benchmark,
 * the visualizer and the tests can treat them the same way
 * (polymorphism) - adding a fifth algorithm only means writing one new
 * class and adding it to {@link #all()}.
 *
 * Owner: Mohammad Atef Azem (shared file)
 */
public interface SortAlgorithm {

    /** Display name, e.g. "Merge Sort". */
    String getName();

    /** Time complexity summary shown in the UI, e.g. "Best O(n log n) | Avg O(n log n) | Worst O(n log n)". */
    String getTimeComplexity();

    /** Extra memory used, e.g. "O(1)" or "O(n)". */
    String getSpaceComplexity();

    /**
     * Sorts {@code a} in ascending order, IN PLACE (the same array is modified),
     * reporting every step to {@code listener}.
     */
    void sort(int[] a, SortListener listener);

    /** Sorts without reporting steps (used for timing). */
    default void sort(int[] a) {
        sort(a, SortListener.NONE);
    }

    /** All algorithms in the project, in the order they appear in menus and charts. */
    static List<SortAlgorithm> all() {
        return List.of(new InsertionSort(), new MergeSort(), new QuickSort(), new HeapSort());
    }
}
