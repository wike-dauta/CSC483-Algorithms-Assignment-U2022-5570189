package sorting;

import java.util.Random;

/**
 * Q2C: Benchmark driver for the three sorting algorithms.
 * Tests all combinations of algorithm x dataset type x input size.
 * Reports mean time, standard deviation, comparison count, and swap/assign count.
 */
public class SortBenchmark {

    static final int RUNS = 5;
    static final int[] SIZES = {100, 1_000, 10_000, 100_000};
    static final Random RNG  = new Random(42);

    // Dataset types
    static final String[] TYPES = {
        "Random", "Sorted", "Reverse Sorted", "Nearly Sorted", "Many Duplicates"
    };

    public static void main(String[] args) {
        System.out.println("================================================================");
        System.out.println("SORTING ALGORITHMS COMPARISON");
        System.out.println("Algorithms: Insertion Sort, Merge Sort, Quick Sort");
        System.out.println("Runs per config: " + RUNS);
        System.out.println("================================================================");

        for (String type : TYPES) {
            System.out.println("\n--- " + type.toUpperCase() + " DATA ---");
            printHeader();

            for (int n : SIZES) {
                int[] base = generateDataset(type, n);

                // Insertion Sort: skip for large random/reverse (too slow)
                boolean skipInsertion = n >= 100_000 &&
                    (type.equals("Random") || type.equals("Reverse Sorted") || type.equals("Many Duplicates"));

                if (skipInsertion) {
                    System.out.printf(
                        "  %-16s %8d  %-12s  %-12s  %-14s  %s%n",
                        "Insertion", n, "N/A", "N/A", "N/A", "N/A"
                    );
                } else {
                    benchmark("Insertion", base, n, "insertion");
                }
                benchmark("Merge", base, n, "merge");
                benchmark("Quick", base, n, "quick");
                System.out.println();
            }
        }

        System.out.println("================================================================");
    }

    /** Runs the named algorithm RUNS times on a copy of base[], prints one result row. */
    static void benchmark(String name, int[] base, int n, String algoKey) {
        double[] times = new double[RUNS];
        long comps = 0, swapsOrAssigns = 0;

        for (int r = 0; r < RUNS; r++) {
            SortAlgorithms.SortResult result;
            switch (algoKey) {
                case "insertion": result = SortAlgorithms.insertionSort(base); break;
                case "merge": result = SortAlgorithms.mergeSort(base);     break;
                default: result = SortAlgorithms.quickSort(base);     break;
            }
            times[r] = result.timeMs;
            comps = result.comparisons;
            swapsOrAssigns = result.swapsOrAssigns;
        }

        double mean = mean(times);
        double std = stdDev(times, mean);

        System.out.printf(
            "  %-16s %8d  %-12.3f  %-12.3f  %-14d  %d%n",
            name, n, mean, std, comps, swapsOrAssigns
        );
    }

    static void printHeader() {
        System.out.printf(
            "  %-16s %8s  %-12s  %-12s  %-14s  %s%n",
            "Algorithm", "n", "Mean (ms)", "StdDev (ms)", "Comparisons", "Swaps/Assigns"
        );
        System.out.println("  " + "-".repeat(85));
    }

    // --- Statistics helpers ---
    static double mean(double[] v) {
        double s = 0; for (double x : v) s += x; return s / v.length;
    }

    static double stdDev(double[] v, double mean) {
        double s = 0; for (double x : v) s += (x - mean) * (x - mean);
        return Math.sqrt(s / v.length);
    }

    // --- Dataset generators ---
    static int[] generateDataset(String type, int n) {
        int[] arr = new int[n];
        switch (type) {
            case "Random":
                for (int i = 0; i < n; i++) arr[i] = RNG.nextInt(n * 10);
                break;
            case "Sorted":
                for (int i = 0; i < n; i++) arr[i] = i;
                break;
            case "Reverse Sorted":
                for (int i = 0; i < n; i++) arr[i] = n - i;
                break;
            case "Nearly Sorted":
                for (int i = 0; i < n; i++) arr[i] = i;
                int swaps = Math.max(1, n / 10); // swap ~10% of elements
                for (int i = 0; i < swaps; i++) {
                    int a = RNG.nextInt(n), b = RNG.nextInt(n);
                    int tmp = arr[a]; arr[a] = arr[b]; arr[b] = tmp;
                }
                break;
            case "Many Duplicates":
                for (int i = 0; i < n; i++) arr[i] = RNG.nextInt(10); // only 10 distinct values
                break;
        }
        return arr;
    }
}
