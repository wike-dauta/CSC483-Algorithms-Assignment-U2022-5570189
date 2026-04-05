package search;

/**
 * Q1B.2 & Q1B.3: The three required search methods and the array-based addProduct.
 * All methods are static so we don't need to start an instance, just do SearchAlgorithms.method().
 */
public class SearchAlgorithms {

    /**
     * Q1B.2: Sequential search by productId.
     * Checks every element from left to right until a match is found.
     * Time is O(n) average and worst case. Works on unsorted arrays.
     */
    public static Product sequentialSearchById(Product[] products, int targetId) {
        for (Product p : products) {
            if (p.getProductId() == targetId) return p;
        }
        return null; // not found
    }

    /**
     * Q1B.2: Binary search by productId.
     * Repeatedly halves the search space by comparing the target to the middle element.
     * Time is O(log n). But requires the array to be sorted by productId.
     */
    public static Product binarySearchById(Product[] products, int targetId) {
        int low = 0, high = products.length - 1;
        while (low <= high) {
            int mid   = (low + high) / 2;
            int midId = products[mid].getProductId();
            if (midId == targetId) return products[mid]; // found
            else if (midId <  targetId) low  = mid + 1; // target is in right half
            else high = mid - 1; // target is in left half
        }
        return null; // not found
    }

    /**
     * Q1B.2: Sequential search by productName.
     * Has to be sequential because product names are not sorted.
     * Case-insensitive comparison. Time is O(n).
     */
    public static Product searchByName(Product[] products, String targetName) {
        for (Product p : products) {
            if (p.getProductName().equalsIgnoreCase(targetName)) return p;
        }
        return null; // not found
    }

    /**
     * Q1B.3: Insert a product into a sorted array, maintaining sorted order.
     * Java arrays are fixed-size, so this returns a new array one element larger.
     * Time: O(n) for shifting. The HybridIndex class handles this more efficiently
     * for repeated insertions using an ArrayList internally.
     */
    public static Product[] addProduct(Product[] products, Product newProduct) {
        Product[] newArr = new Product[products.length + 1];
        int pos = 0;

        // copy elements smaller than newProduct into new array
        while (pos < products.length &&
               products[pos].getProductId() < newProduct.getProductId()) {
            newArr[pos] = products[pos];
            pos++;
        }

        // insert the new product at the correct position
        newArr[pos] = newProduct;

        // copy the remaining elements (those with larger IDs)
        for (int i = pos; i < products.length; i++) {
            newArr[i + 1] = products[i];
        }

        return newArr;
    }
}
