package algorithms;

/**
 * Insertion Sort.
 *
 * Idea: like sorting playing cards in your hand. The left part of the array
 * is always sorted. Take the next element (the "key") and shift every bigger
 * element one step to the right until the key's correct spot is found.
 *
 *   Best case    O(n)    - already sorted: each key is compared once, no shifts
 *   Average case O(n^2)  - random input: each key moves about halfway back
 *   Worst case   O(n^2)  - reversed input: each key moves all the way to the front
 *   Space        O(1)    - sorts in place, only one extra variable (key)
 *   Stable       yes     - equal elements keep their original order
 *
 * Owner: Mohammad Atef Azem
 */
public class InsertionSort implements SortAlgorithm {

    @Override
    public String getName() {
        return "Insertion Sort";
    }

    @Override
    public String getTimeComplexity() {
        return "Best O(n) | Avg O(n²) | Worst O(n²)";
    }

    @Override
    public String getSpaceComplexity() {
        return "O(1)";
    }

    @Override
    public void sort(int[] a, SortListener listener) {
        int n = a.length;

        for (int i = 1; i < n; i++) {
            int key = a[i];       // the element we are inserting
            int j = i - 1;        // start comparing with the element on its left

            // Shift every element bigger than key one position to the right.
            while (j >= 0) {
                listener.onCompare(j, j + 1);
                if (a[j] <= key) {
                    break;        // found the spot (<= keeps the sort stable)
                }
                a[j + 1] = a[j];
                // For the visualizer we report the shift as a swap: visually,
                // the key moves one step left and a[j] moves one step right.
                listener.onSwap(j, j + 1);
                j--;
            }
            a[j + 1] = key;       // drop the key into the gap
        }

        for (int i = 0; i < n; i++) {
            listener.onSorted(i);
        }
    }
}
