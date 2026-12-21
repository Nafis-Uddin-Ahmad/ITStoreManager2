# IT Store Manager

A desktop-based Java Swing OOP application for managing an IT accessory store (**Mouse**, **Keyboard**, and **Headphone**).

## Features
- **Startup Category Prompt:** Asks which category (Mouse, Keyboard, or Headphone) to browse on launch.
- **Product Catalog:** Pre-loaded with 5 popular products per category, showing prices (৳) and real-time stock.
- **Checkout & Stock Update:** Calculates total bill and automatically updates remaining stock after purchase.
- **Live Inventory Dashboard:** Displays total products, units in stock, and low-stock alerts (`< 7`).
- **Add New Product:** Add new items to any category with validation.
- **Update Price:** Modify prices for existing products instantly.

## Project Structure
```text
src/
├── main/
│   └── Main.java
├── model/
│   └── Product.java
├── service/
│   └── StoreService.java
└── ui/
    └── StoreGUI.java