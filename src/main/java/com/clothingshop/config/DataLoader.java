package com.clothingshop.config;

import com.clothingshop.inventory.InventoryManager;
import com.clothingshop.model.Product;
import com.clothingshop.repository.ProductRepository;
import com.clothingshop.service.OrderProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * DataLoader runs once at application startup.
 *
 * UPDATED to:
 *   1. Load products WITH stock quantities
 *   2. Initialize InventoryManager (loads stock into memory)
 *   3. Start the 3 Worker threads (ExecutorService)
 */
@Component
public class DataLoader implements CommandLineRunner {

    @Autowired private ProductRepository    productRepository;
    @Autowired private InventoryManager     inventoryManager;
    @Autowired private OrderProcessingService orderProcessingService;

    @Override
    public void run(String... args) {

        // ── STEP 1: Load sample products if DB is empty ──
        if (productRepository.count() == 0) {
            System.out.println("\n=== Loading sample products with stock ===");
            loadSampleProducts();
            System.out.println("=== Products loaded ===\n");
        } else {
            System.out.println("\n=== Products already exist, skipping insert ===\n");
        }

        // ── STEP 2: Load inventory into InventoryManager ──
        // This fills the in-memory stockMap from MongoDB
        System.out.println("=== Initializing Inventory Manager ===");
        inventoryManager.loadInventory();

        // ── STEP 3: Start worker threads ──
        // 3 consumer threads start waiting for orders
        orderProcessingService.startWorkers();

        System.out.println("=== 🚀 System Ready! ===\n");
    }

    private void loadSampleProducts() {
        // Each product now has a stock quantity
        productRepository.save(new Product(
            "Men's Classic White Shirt", 29.99, "Men",
            "https://images.unsplash.com/photo-1598300042247-d088f8ab3a91?w=400",
            "Crisp white cotton shirt, perfect for office or casual wear.", 15));

        productRepository.save(new Product(
            "Men's Slim Fit Jeans", 49.99, "Men",
            "https://images.unsplash.com/photo-1542272604-787c3835535d?w=400",
            "Dark blue slim-fit denim jeans for a sharp, modern look.", 10));

        productRepository.save(new Product(
            "Men's Graphic T-Shirt", 19.99, "Men",
            "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400",
            "Comfortable crew-neck graphic tee for everyday casual wear.", 20));

        productRepository.save(new Product(
            "Men's Chino Pants", 39.99, "Men",
            "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=400",
            "Versatile khaki chinos suitable for both office and weekend.", 8));

        productRepository.save(new Product(
            "Men's Denim Jacket", 59.99, "Men",
            "https://images.unsplash.com/photo-1551537482-f2075a1d41f2?w=400",
            "Classic denim jacket — a timeless wardrobe essential.", 5));

        productRepository.save(new Product(
            "Women's Floral Summer Dress", 44.99, "Women",
            "https://images.unsplash.com/photo-1572804013427-4d7ca7268217?w=400",
            "Light floral midi dress, perfect for warm sunny days.", 12));

        productRepository.save(new Product(
            "Women's High-Waist Jeans", 54.99, "Women",
            "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?w=400",
            "Trendy high-waist skinny jeans with a flattering silhouette.", 7));

        productRepository.save(new Product(
            "Women's Casual Blazer", 69.99, "Women",
            "https://images.unsplash.com/photo-1594938298603-c8148c4b4a17?w=400",
            "Smart casual blazer — effortlessly stylish for any occasion.", 6));

        productRepository.save(new Product(
            "Women's Knit Sweater", 34.99, "Women",
            "https://images.unsplash.com/photo-1576566588028-4147f3842f27?w=400",
            "Cozy oversized knit sweater, perfect for cooler evenings.", 9));

        productRepository.save(new Product(
            "Women's Midi Skirt", 37.99, "Women",
            "https://images.unsplash.com/photo-1583496661160-fb5886a0aaaa?w=400",
            "Elegant pleated midi skirt — pairs beautifully with any top.", 11));
    }
}
