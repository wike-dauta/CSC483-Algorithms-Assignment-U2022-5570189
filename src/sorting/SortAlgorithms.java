package sorting;

import java.util.Arrays;

/**
 * Q2C: Implementations of three sorting algorithms.
 * Each method accepts an int[] input, works on an internal copy (leaving the
 * original unchanged so the same dataset can be reused), and returns a SortResult
 * containing the time taken, comparison count, and swap/assignment count.
 */
public class SortAlgorithms {

    /** Holds the metrics collected from a single sort run. */
    public static class SortResult {
        public final long   comparisons;
        public final long   swapsOrAssigns; // "assigns" for merge sort, "swaps" for others
        public final double timeMs;

        SortResult(long comparisons, long swapsOrAssigns, double timeMs) {
            this.comparisons = comparisons;
            this.swapsOrAssigns = swapsOrAssigns;
            this.timeMs = timeMs;
        }
    }

    // INSERTION SORT  O(n) best | O(n^2) average and worst | O(1) space | stable

    public static SortResult insertionSort(int[] input) {
        int[]  arr   = Arrays.copyOf(input, input.length);
        long[] comps = {0}, swaps = {0};

        long start = System.nanoTime();
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i]; // element to be placed in the sorted portion
            int j   = i - 1;
            // shift elements that are greater than key one position to the right
            while (j >= 0) {
                comps[0]++;
                if (arr[j] > key) { arr[j + 1] = arr[j]; swaps[0]++; j--; }
                else              { break; }
            }
            arr[j + 1] = key;
        }
        double ms = (System.nanoTime() - start) / 1_000_000.0;
        return new SortResult(comps[0], swaps[0], ms);
    }

    // MERGE SORT  O(n log n) all cases | O(n) space | stable
    // Counts array assignments instead of swaps (uses auxiliary array).

    public static SortResult mergeSort(int[] input) {
        int[]  arr = Arrays.copyOf(input, input.length);
        long[] comps = {0}, assigns = {0};

        long start = System.nanoTime();
        mergeSortHelper(arr, 0, arr.length - 1, comps, assigns);
        double ms = (System.nanoTime() - start) / 1_000_000.0;
        return new SortResult(comps[0], assigns[0], ms);
    }

    private static void mergeSortHelper(int[] arr, int left, int right, long[] comps, long[] assigns) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSortHelper(arr, left,    mid,   comps, assigns);
        mergeSortHelper(arr, mid + 1, right, comps, assigns);
        merge(arr, left, mid, right, comps, assigns);
    }

    private static void merge(int[] arr, int left, int mid, int right, long[] comps, long[] assigns) {
        int[] temp = new int[right - left + 1];
        int i = left, j = mid + 1, k = 0;

        // merge the two halves into temp, picking the smaller front element each time
        while (i <= mid && j <= right) {
            comps[0]++;
            if (arr[i] <= arr[j]) temp[k++] = arr[i++];
            else                  temp[k++] = arr[j++];
            assigns[0]++;
        }
        while (i <= mid)  { temp[k++] = arr[i++]; assigns[0]++; }
        while (j <= right) { temp[k++] = arr[j++]; assigns[0]++; }

        // copy merged result back into the original array
        for (int x = 0; x < temp.length; x++) { arr[left + x] = temp[x]; assigns[0]++; }
    }

    // QUICK SORT  O(n log n) avg | O(n^2) worst | O(log n) space (stack) | not stable
    // Uses a randomised pivot to avoid O(n^2) on already-sorted input.

    public static SortResult quickSort(int[] input) {
        int[]  arr = Arrays.copyOf(input, input.length);
        long[] comps = {0}, swaps = {0};

        long start = System.nanoTime();
        quickSortHelper(arr, 0, arr.length - 1, comps, swaps);
        double ms = (System.nanoTime() - start) / 1_000_000.0;
        return new SortResult(comps[0], swaps[0], ms);
    }

    private static void quickSortHelper(int[] arr, int low, int high, long[] comps, long[] swaps) {
        if (low >= high) return;
        int p = partition(arr, low, high, comps, swaps);
        quickSortHelper(arr, low, p - 1, comps, swaps);
        quickSortHelper(arr, p + 1, high, comps, swaps);
    }

    private static int partition(int[] arr, int low, int high, long[] comps, long[] swaps) {
        // randomise pivot position to avoid O(n^2) worst case on sorted input
        int pivotPos = low + (int) (Math.random() * (high - low + 1));
        swap(arr, pivotPos, high, swaps); // move pivot to end
        int pivot = arr[high];

        int i = low - 1; // i tracks the boundary of elements <= pivot
        for (int j = low; j < high; j++) {
            comps[0]++;
            if (arr[j] <= pivot) { i++; swap(arr, i, j, swaps); }
        }
        swap(arr, i + 1, high, swaps); // place pivot in its correct sorted position
        return i + 1;
    }

    private static void swap(int[] arr, int a, int b, long[] swaps) {
        if (a == b) return;
        int tmp = arr[a]; arr[a] = arr[b]; arr[b] = tmp;
        swaps[0]++;
    }
}
