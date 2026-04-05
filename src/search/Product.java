package search;

// Q1B.1: Product class representing a single item in the TechMart catalogue.
public class Product {

    private int productId;
    private String productName;
    private String category;
    private double price;
    private int stockQuantity;

    public Product(int productId, String productName, String category, double price, int stockQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getStockQuantity()  { return stockQuantity; }

    @Override
    public String toString() {
        return String.format(
            "Product[id=%-6d name=%-30s category=%-15s price=%8.2f stock=%d]",
            productId, productName, category, price, stockQuantity
        );
    }
}
