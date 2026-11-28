package algorithms;

/**
 * Receives a notification every time a sorting algorithm does something
 * interesting (compare, swap, write, ...).
 *
 * Why this exists:
 *   - The VISUALIZER passes a listener that animates each step.
 *   - The BENCHMARK passes {@link #NONE}, which does nothing, so timing
 *     measures the algorithm itself and not the drawing.
 *   - The benchmark also uses a counting listener to count comparisons.
 *
 * All methods are "default" (empty), so a listener only overrides the
 * events it cares about.
 *
 * Owner: Mohammad Atef Azem (shared file)
 */
public interface SortListener {

    /** The algorithm compared the values at positions i and j. */
    default void onCompare(int i, int j) { }

    /** The algorithm swapped the values at positions i and j. */
    default void onSwap(int i, int j) { }

    /** The algorithm wrote {@code value} into position {@code index} (used by Merge Sort). */
    default void onWrite(int index, int value) { }

    /** The element at {@code index} was chosen as the pivot (used by Quick Sort). */
    default void onPivot(int index) { }

    /** The element at {@code index} is now in its final sorted position. */
    default void onSorted(int index) { }

    /** A listener that ignores everything. Used when timing. */
    SortListener NONE = new SortListener() { };
}
