package algorithms;

/**
 * Heap Sort (using a max heap).
 *
 * Idea:
 *   1. Build a MAX HEAP from the input array.
 *   2. The largest element is now at the root.
 *   3. Swap the root with the last element of the heap.
 *   4. Reduce the heap size and restore the heap property.
 *   5. Repeat until the entire array is sorted.
 *
 * Best case     O(n log n) - standard analysis for distinct keys
 * Average case  O(n log n)
 * Worst case    O(n log n) - regardless of the input order
 * Space         O(1)      - iterative heapify, sorts in place
 * Stable        no
 *
 * Building the initial max heap takes O(n) time.
 * Each heapify operation takes at most O(log n) time.
 *
 * Unlike Quick Sort, Heap Sort guarantees O(n log n)
 * worst-case running time.
 *
 * The listener reports comparisons, swaps and sorted
 * elements to the visualizer and benchmark.
 *
 * Owner: Abdullah Salah Alshatti
 */
public class HeapSort implements SortAlgorithm {

    @Override
    public String getName() {
        return "Heap Sort";
    }
    @Override
    public String getTimeComplexity() {
        return "Best O(n log n) | Avg O(n log n) | Worst O(n log n)";
    }

    @Override
    public String getSpaceComplexity() {
        return "O(1)";
    }
    @Override
    public void sort(int[] a, SortListener listener) {
        int n = a.length;
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(a, n, i, listener);
        }
        for (int i = n - 1; i > 0; i--) {
            swap(a, 0, i, listener);
            listener.onSorted(i);
            heapify(a, i, 0, listener);
        }

        if (n > 0) {
            listener.onSorted(0);
        }
    }

    private void heapify(int[] a, int n, int i,
                         SortListener listener) {
        while (i < n / 2) {
            int largest = i;
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            if (left < n) {
                listener.onCompare(left, largest);

                if (a[left] > a[largest]) {
                    largest = left;
                }
            }
            if (right < n) {
                listener.onCompare(right, largest);

                if (a[right] > a[largest]) {
                    largest = right;
                }
            }
            if (largest == i) {
                break;
            }

            swap(a, i, largest, listener);
            i = largest;
        }
    }
    private void swap(int[] a, int i, int j,
                      SortListener listener) {

        if (i == j) {
            return;
        }

        int temp = a[i];
        a[i] = a[j];
        a[j] = temp;

        listener.onSwap(i, j);
    }
}