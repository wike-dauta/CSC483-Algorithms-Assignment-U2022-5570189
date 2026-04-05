package search;

import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

/**
 * Q1B.3 + Q1C: Driver and benchmark for Q1.
 * Generates 100,000 random products, measures and compares search performance.
 * Run: java -cp src search.SearchBenchmark
 */
public class SearchBenchmark {

    static final int N     = 100_000;
    static final int RUNS = 5;       // average over this many runs for each timing
    static final Random RNG = new Random(42); // fixed seed = reproducible results

    static final String[] CATEGORIES = {
        "Electronics", "Laptops", "Phones", "Tablets", "Accessories"
    };

    public static void main(String[] args) {

        // --- Dataset generation ---
        // Generate 200,000 unique IDs in range [1, 200000], shuffle, take first N.
        // This guarantees uniqueness without any retry loop.
        Integer[] allIds = new Integer[200_000];
        for (int i = 0; i < allIds.length; i++) allIds[i] = i + 1;
        Collections.shuffle(Arrays.asList(allIds), RNG);

        Product[] products = new Product[N];
        for (int i = 0; i < N; i++) {
            int id = allIds[i];
            products[i] = new Product(
                id,
                "Product_" + id,
                CATEGORIES[i % CATEGORIES.length],
                10.0 + RNG.nextDouble() * 990.0,
                RNG.nextInt(100)
            );
        }

        // Sort by productId. A required precondition for binary search
        Arrays.sort(products, (a, b) -> Integer.compare(a.getProductId(), b.getProductId()));

        System.out.println("================================================================");
        System.out.printf( "TECHMART SEARCH PERFORMANCE ANALYSIS (n = %,d products)%n", N);
        System.out.println("================================================================\n");

        // ---- Sequential Search ----
        System.out.println("SEQUENTIAL SEARCH:");

        // Best case: target is the very first element (index 0)
        double seqBest = avgTime(() -> SearchAlgorithms.sequentialSearchById(products, products[0].getProductId()));
        System.out.printf("  Best Case  (ID at index 0):   %8.3f ms%n", seqBest);

        // Average case: target is somewhere in the middle
        double seqAvg = avgTime(() -> SearchAlgorithms.sequentialSearchById(products, products[N / 2].getProductId()));
        System.out.printf("  Average Case (ID at middle):  %8.3f ms%n", seqAvg);

        // Worst case: target does not exist -- every element is checked
        double seqWorst = avgTime(() -> SearchAlgorithms.sequentialSearchById(products, -1));
        System.out.printf("  Worst Case (ID not found):    %8.3f ms%n%n", seqWorst);

        // ---- Binary Search ----
        System.out.println("BINARY SEARCH:");

        // Best case: target is the exact middle element (found in 1 comparison)
        double binBest = avgTime(() -> SearchAlgorithms.binarySearchById(products, products[N / 2].getProductId()));
        System.out.printf("  Best Case  (ID at middle):    %8.3f ms%n", binBest);

        // Average case: target at a random position
        double binAvg = avgTime(() -> SearchAlgorithms.binarySearchById(products, products[N / 4].getProductId()));
        System.out.printf("  Average Case (random pos):    %8.3f ms%n", binAvg);

        // Worst case: target does not exist -- full log(n) traversal
        double binWorst = avgTime(() -> SearchAlgorithms.binarySearchById(products, -1));
        System.out.printf("  Worst Case (ID not found):    %8.3f ms%n%n", binWorst);

        double ratio = (seqAvg > 0 && binAvg > 0) ? seqAvg / binAvg : Double.NaN;
        System.out.printf("PERFORMANCE IMPROVEMENT: Binary search is ~%.0fx faster on average%n%n", ratio);

        // ---- Hybrid Name Search (Q1C) ---- ###
        System.out.println("HYBRID NAME SEARCH:");

        // Bulk-load into the hybrid index from the pre-sorted array (O(n))
        HybridIndex hybrid = new HybridIndex();
        hybrid.bulkLoad(products);

        // Time: searching by name (O(1) HashMap lookup)
        String targetName = products[N / 2].getProductName();
        double nameSearch = avgTime(() -> hybrid.searchByName(targetName));
        System.out.printf("  Average search time (by name): %8.6f ms%n", nameSearch);

        // Time: inserting new products one at a time into the existing index (O(n) each)
        // I use IDs from allIds[N..N+99]. Guaranteed not in the existing catalogue
        Product[] newProds = new Product[100];
        for (int i = 0; i < 100; i++) {
            int id = allIds[N + i];
            newProds[i] = new Product(id, "NewProduct_" + id, "New", 50.0, 10);
        }

        long insertTotal = 0;
        for (Product p : newProds) {
            long t0 = System.nanoTime();
            hybrid.addProduct(p);
            insertTotal += System.nanoTime() - t0;
        }
        double avgInsert = insertTotal / (double) newProds.length / 1_000_000.0;
        System.out.printf("  Average insert time (addProduct): %8.3f ms%n", avgInsert);

        System.out.println("\n================================================================");

        // ---- Demonstrate addProduct on a small array (Q1B.3) ----
        System.out.println("\nDEMO: addProduct on a small sorted array");
        Product[] small = {
            new Product(10, "Alpha",   "A", 9.99,  5),
            new Product(30, "Charlie", "C", 29.99, 2),
            new Product(50, "Echo",    "E", 49.99, 8)
        };
        Product newProd = new Product(20, "Bravo", "B", 19.99, 3);
        System.out.println("  Before: " + Arrays.toString(Arrays.stream(small).map(p -> p.getProductId()).toArray()));
        small = SearchAlgorithms.addProduct(small, newProd);
        System.out.println("  After:  " + Arrays.toString(Arrays.stream(small).map(p -> p.getProductId()).toArray()));
        System.out.println("================================================================");
    }

    /** Runs the given operation RUNS times and returns the average time in milliseconds. */
    static double avgTime(Runnable op) {
        long total = 0;
        for (int i = 0; i < RUNS; i++) {
            long start = System.nanoTime();
            op.run();
            total += System.nanoTime() - start;
        }
        return total / (double) RUNS / 1_000_000.0;
    }
}
