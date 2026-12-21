package model;

public class Product {
    private String id;
    private String category; // Mouse, Keyboard, Headphone
    private String name;
    private double price;
    private int stock;

    public Product(String id, String category, String name, double price, int stock) {
        this.id = id;
        this.category = category;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getId() { return id; }
    public String getCategory() { return category; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }

    public void setPrice(double price) { this.price = price; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return name + " - ৳" + (int) price + " (Stock: " + stock + ")";
    }
}