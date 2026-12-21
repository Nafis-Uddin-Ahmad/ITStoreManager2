package service;

import java.util.ArrayList;
import java.util.List;
import model.Product;

public class StoreService {
    private final List<Product> products = new ArrayList<>();

    public StoreService() {
        seedProducts();
    }

    private void seedProducts() {
        // Mouse (5)
        products.add(new Product("M-101", "Mouse", "Logitech G102 Lightsync", 2300, 15));
        products.add(new Product("M-102", "Mouse", "Razer DeathAdder Essential", 2800, 12));
        products.add(new Product("M-103", "Mouse", "Logitech G304 Wireless", 4200, 10));
        products.add(new Product("M-104", "Mouse", "Glorious Model O", 5600, 8));
        products.add(new Product("M-105", "Mouse", "SteelSeries Rival 3", 3600, 14));

        // Keyboard (5)
        products.add(new Product("K-201", "Keyboard", "Royal Kludge RK61", 5800, 9));
        products.add(new Product("K-202", "Keyboard", "Keychron C1 Mechanical", 7200, 7));
        products.add(new Product("K-203", "Keyboard", "Aula F75 Wireless", 8500, 6));
        products.add(new Product("K-204", "Keyboard", "Redragon K552 Kumara", 4100, 15));
        products.add(new Product("K-205", "Keyboard", "Logitech K120 Wired", 1250, 25));

        // Headphone (5)
        products.add(new Product("H-301", "Headphone", "HyperX Cloud Stinger 2", 6200, 10));
        products.add(new Product("H-302", "Headphone", "Sony WH-CH520", 5900, 8));
        products.add(new Product("H-303", "Headphone", "JBL Tune 760NC", 8900, 5));
        products.add(new Product("H-304", "Headphone", "Logitech G Pro X", 13500, 6));
        products.add(new Product("H-305", "Headphone", "Fantech HG11 Captain 7.1", 2650, 16));
    }

    public List<Product> getByCategory(String category) {
        List<Product> list = new ArrayList<>();
        for (Product p : products) {
            if (p.getCategory().equalsIgnoreCase(category)) {
                list.add(p);
            }
        }
        return list;
    }

    public List<Product> getAllProducts() {
        return products;
    }

    public Product findById(String id) {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }

    public boolean addProduct(String category, String name, double price, int stock) {
        if (name == null || name.trim().isEmpty() || price <= 0 || stock < 0) {
            return false;
        }
        String prefix = category.equals("Mouse") ? "M-" : category.equals("Keyboard") ? "K-" : "H-";
        int nextNum = 100 + getByCategory(category).size() + 1;
        String id = prefix + nextNum;
        while (findById(id) != null) {
            nextNum++;
            id = prefix + nextNum;
        }
        products.add(new Product(id, category, name.trim(), price, stock));
        return true;
    }

    public boolean updatePrice(String productId, double newPrice) {
        Product p = findById(productId);
        if (p == null || newPrice <= 0) {
            return false;
        }
        p.setPrice(newPrice);
        return true;
    }

    public String checkout(Product product, int qty) {
        if (product == null) return "Please select a product.";
        if (qty <= 0) return "Quantity must be at least 1.";
        if (qty > product.getStock()) {
            return "Not enough stock! Remaining " + product.getName() + ": " + product.getStock();
        }
        product.setStock(product.getStock() - qty);
        double total = product.getPrice() * qty;
        return "Checkout Successful!\n"
                + "Item: " + product.getName() + " (" + product.getCategory() + ")\n"
                + "Quantity: " + qty + "\n"
                + "Total Bill: ৳" + (int) total + "\n"
                + "Remaining Stock: " + product.getStock();
    }
}