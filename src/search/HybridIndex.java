package search;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Q1C: Hybrid search data structure.
 * This implementation has two internal structures:
 * -An ArrayList sorted by productId, supporting binary search (O(log n) by ID)
 * -A HashMap keyed by productName, supporting O(1) average name lookups
 * New products can be added at any time without rebuilding either structure.
 * The sorted order is preserved on every insert so binary search always works.
 */
public class HybridIndex {

    // sorted by productId at all times. Used for binary search
    private final ArrayList<Product> sortedById = new ArrayList<>();

    // productName -> Product mapping. Used for O(1) name lookup
    private final HashMap<String, Product> nameIndex = new HashMap<>();

    /**
     * Bulk-load from a pre-sorted array. Much faster than inserting one by one
     * (O(n) vs O(n²)) because no shifting is needed when elements arrive in order.
     */
    public void bulkLoad(Product[] sortedProducts) {
        for (Product p : sortedProducts) {
            sortedById.add(p); // append in order: O(1) amortised
            nameIndex.put(p.getProductName(), p); // index by name: O(1)
        }
    }

    /**
     * Add a single new product, maintaining sorted order.
     * Used for adding individual products to an existing catalogue.
     * Time is O(log n) to find insert position + O(n) to shift so an overall O(n).
     */
    public void addProduct(Product p) {
        int pos = findInsertPos(p.getProductId());
        sortedById.add(pos, p); // ArrayList shifts elements: O(n)
        nameIndex.put(p.getProductName(), p); // hash update: O(1)
    }

    /** Binary search to find the correct insertion index for a given ID. O(log n). */
    private int findInsertPos(int targetId) {
        int low = 0, high = sortedById.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            if (sortedById.get(mid).getProductId() < targetId) low  = mid + 1;
            else high = mid - 1;
        }
        return low;
    }

    // Search by product name. O(1) average (HashMap lookup). Returns null if not found.
    public Product searchByName(String name) {
        return nameIndex.get(name);
    }

    // Search by productId using binary search on the sorted list. O(log n). Returns null if not found.
    public Product searchById(int targetId) {
        int low = 0, high = sortedById.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            Product p = sortedById.get(mid);
            if (p.getProductId() == targetId) return p;
            else if (p.getProductId() < targetId) low = mid + 1;
            else high = mid - 1;
        }
        return null;
    }

    public int size() { return sortedById.size(); }
}
