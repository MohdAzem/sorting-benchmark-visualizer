package algorithms;

/**
 * Quick Sort (Lomuto partition, last element as pivot).
 *
 * Idea (divide and conquer):
 *   1. Pick a PIVOT (here: the last element of the range).
 *   2. PARTITION - move everything smaller than the pivot to its left and
 *      everything bigger to its right. The pivot is now in its final place.
 *   3. Recursively sort the left part and the right part.
 *
 *   Best / Average  O(n log n) - the pivot splits the range roughly in half
 *   Worst           O(n^2)     - the pivot is always the smallest or largest
 *                               element, e.g. on ALREADY SORTED or REVERSED input,
 *                               so every partition only removes one element
 *   Space           O(log n)   - recursion stack (see the trick below)
 *   Stable          no
 *
 * We deliberately keep the simple "last element" pivot so the benchmark can
 * SHOW the O(n^2) worst case on sorted input. A real library would use a
 * random or median-of-three pivot to avoid it.
 *
 * Stack-depth trick: a naive version recurses on both sides, so on sorted
 * input with n = 50,000 the recursion goes 50,000 levels deep and crashes with
 * StackOverflowError. Instead we recurse only into the SMALLER side and loop
 * on the bigger side. The smaller side is at most half the range, so the
 * stack depth is at most log2(n) - even in the worst case. The running time
 * is still O(n^2) in the worst case; only the memory is fixed.
 *
 * Owner: Mohammad Waleed Alghais
 */
public class QuickSort implements SortAlgorithm {

    @Override
    public String getName() {
        return "Quick Sort";
    }

    @Override
    public String getTimeComplexity() {
        return "Best O(n log n) | Avg O(n log n) | Worst O(n²)";
    }

    @Override
    public String getSpaceComplexity() {
        return "O(log n)";
    }

    @Override
    public void sort(int[] a, SortListener listener) {
        quickSort(a, 0, a.length - 1, listener);
    }

    /** Sorts a[low..high] (both ends inclusive). */
    private void quickSort(int[] a, int low, int high, SortListener listener) {
        while (low < high) {
            int p = partition(a, low, high, listener);   // pivot ends up at index p
            listener.onSorted(p);

            // Recurse into the smaller side, loop on the larger side.
            if (p - low < high - p) {
                quickSort(a, low, p - 1, listener);
                low = p + 1;
            } else {
                quickSort(a, p + 1, high, listener);
                high = p - 1;
            }
        }
        if (low == high) {
            listener.onSorted(low);   // a single element is trivially in place
        }
    }

    /**
     * Lomuto partition. Uses a[high] as the pivot and returns its final index.
     * After this call: a[low..p-1] < pivot <= a[p+1..high].
     */
    private int partition(int[] a, int low, int high, SortListener listener) {
        int pivot = a[high];
        listener.onPivot(high);

        int i = low;   // a[low..i-1] holds the elements smaller than the pivot
        for (int j = low; j < high; j++) {
            listener.onCompare(j, high);
            if (a[j] < pivot) {
                swap(a, i, j, listener);
                i++;
            }
        }
        swap(a, i, high, listener);   // put the pivot right after the smaller elements
        return i;
    }

    private void swap(int[] a, int i, int j, SortListener listener) {
        if (i == j) {
            return;
        }
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
        listener.onSwap(i, j);
    }
}
