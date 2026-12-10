package algorithms;

/**
 * Merge Sort (top-down, recursive).
 *
 * Idea (divide and conquer):
 *   1. DIVIDE   - split the array into two halves
 *   2. CONQUER  - sort each half recursively
 *   3. COMBINE  - merge the two sorted halves into one sorted array
 *
 * The array is halved log2(n) times, and each level of merging touches all
 * n elements, so the total work is n * log n - no matter what the input looks like.
 *
 *   Best / Average / Worst  O(n log n)
 *   Space                   O(n)  - one temporary array of size n (allocated ONCE,
 *                                   then reused by every merge) + O(log n) recursion stack
 *   Stable                  yes
 *
 * Recurrence: T(n) = 2T(n/2) + O(n)  =>  T(n) = O(n log n)  (Master Theorem, case 2)
 *
 * Owner: Hisham Abdalrahem Al-Muzaini
 */
public class MergeSort implements SortAlgorithm {

    @Override
    public String getName() {
        return "Merge Sort";
    }

    @Override
    public String getTimeComplexity() {
        return "Best O(n log n) | Avg O(n log n) | Worst O(n log n)";
    }

    @Override
    public String getSpaceComplexity() {
        return "O(n)";
    }

    @Override
    public void sort(int[] a, SortListener listener) {
        if (a.length < 2) {
            return;
        }
        int[] temp = new int[a.length];   // allocated once, shared by all merges
        mergeSort(a, temp, 0, a.length - 1, listener);
    }

    /** Sorts a[left..right] (both ends inclusive). */
    private void mergeSort(int[] a, int[] temp, int left, int right, SortListener listener) {
        if (left >= right) {
            return;                        // 0 or 1 element: already sorted (base case)
        }
        int mid = left + (right - left) / 2;   // avoids int overflow of (left + right)

        mergeSort(a, temp, left, mid, listener);
        mergeSort(a, temp, mid + 1, right, listener);
        merge(a, temp, left, mid, right, listener);
    }

    /** Merges the sorted runs a[left..mid] and a[mid+1..right]. */
    private void merge(int[] a, int[] temp, int left, int mid, int right, SortListener listener) {
        // Copy the range into temp, then merge back into a.
        for (int k = left; k <= right; k++) {
            temp[k] = a[k];
        }

        int i = left;        // next unused element of the left half
        int j = mid + 1;     // next unused element of the right half
        int k = left;        // next free position in a

        while (i <= mid && j <= right) {
            listener.onCompare(i, j);
            if (temp[i] <= temp[j]) {      // <= keeps the sort stable
                a[k] = temp[i++];
            } else {
                a[k] = temp[j++];
            }
            listener.onWrite(k, a[k]);
            k++;
        }
        // Copy whatever is left over (only one of these loops actually runs).
        while (i <= mid) {
            a[k] = temp[i++];
            listener.onWrite(k, a[k]);
            k++;
        }
        while (j <= right) {
            a[k] = temp[j++];
            listener.onWrite(k, a[k]);
            k++;
        }

        if (left == 0 && right == a.length - 1) {   // final merge: everything is in place
            for (int x = 0; x < a.length; x++) {
                listener.onSorted(x);
            }
        }
    }
}
