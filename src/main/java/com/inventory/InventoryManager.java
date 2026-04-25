package com.clothingshop.inventory;

import com.clothingshop.model.Product;
import com.clothingshop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ═══════════════════════════════════════════════════════════════
 * THREAD-SAFE INVENTORY MANAGER
 * ═══════════════════════════════════════════════════════════════
 *
 * This is the most important class for the multithreading aspect.
 * It solves the RACE CONDITION problem from your project document:
 *
 *   "Without synchronization, two customers buying the last item
 *    → both orders accepted → NEGATIVE STOCK"
 *
 * HOW IT WORKS:
 * - Keeps stock levels in a ConcurrentHashMap (thread-safe map)
 * - Uses 'synchronized' keyword on critical methods
 * - Only ONE thread can reduce stock at a time
 * - Prevents overselling even with 100 concurrent orders
 *
 * RACE CONDITION EXAMPLE (what we prevent):
 *   Thread-1: checks stock = 1 ✓
 *   Thread-2: checks stock = 1 ✓  ← both see stock available!
 *   Thread-1: reduces stock → 0
 *   Thread-2: reduces stock → -1  ← WITHOUT sync: DISASTER!
 *   Thread-1: reduces stock → 0
 *   Thread-2: REJECTED          ← WITH sync: SAFE!
 *
 * @Component means Spring creates ONE instance shared by all threads
 */
@Component
public class InventoryManager {

    @Autowired
    private ProductRepository productRepository;

    /**
     * In-memory stock map: productId → current stock count
     * ConcurrentHashMap is thread-safe for reads.
     * But we still use 'synchronized' for the check+update operation.
     */
    private final Map<String, Integer> stockMap = new ConcurrentHashMap<>();

    /**
     * Load all product stocks from MongoDB into memory.
     * Called once at startup by DataLoader.
     */
    public void loadInventory() {
        stockMap.clear();
        productRepository.findAll().forEach(product -> {
            stockMap.put(product.getId(), product.getStock());
            System.out.printf("[INVENTORY] Loaded: %-35s | Stock: %d%n",
                product.getName(), product.getStock());
        });
        System.out.println("[INVENTORY] ✅ Inventory loaded for "
            + stockMap.size() + " products.");
    }

    /**
     * ══════════════════════════════════════════════════════
     * SYNCHRONIZED: Try to reserve stock for an order.
     * ══════════════════════════════════════════════════════
     *
     * 'synchronized' means only ONE thread can run this at a time.
     * If Thread-1 is inside, Thread-2 WAITS at the door.
     * This completely prevents race conditions.
     *
     * @param productId  the product to reserve
     * @param quantity   how many units needed
     * @param threadName which worker thread is asking (for logging)
     * @return true if stock was reserved successfully, false if insufficient
     */
    public synchronized boolean reserveStock(String productId,
                                              int quantity,
                                              String threadName) {
        Integer currentStock = stockMap.get(productId);

        // Product not found in inventory
        if (currentStock == null) {
            System.out.printf("[INVENTORY] ❌ %s: Product %s not found%n",
                threadName, productId);
            return false;
        }

        // Not enough stock
        if (currentStock < quantity) {
            System.out.printf("[INVENTORY] ❌ %s: Insufficient stock for %s " +
                "| Requested: %d | Available: %d%n",
                threadName, productId, quantity, currentStock);
            return false;
        }

        // ── SAFE: Reserve the stock ──
        int newStock = currentStock - quantity;
        stockMap.put(productId, newStock);

        // Also persist to MongoDB so it survives restarts
        productRepository.findById(productId).ifPresent(product -> {
            product.setStock(newStock);
            productRepository.save(product);
        });

        System.out.printf("[INVENTORY] ✅ %s: Reserved %d unit(s) of %s " +
            "| Remaining stock: %d%n",
            threadName, quantity, productId, newStock);
        return true;
    }

    /**
     * ══════════════════════════════════════════════════════
     * SYNCHRONIZED: Release stock back (e.g. if payment fails).
     * ══════════════════════════════════════════════════════
     *
     * @param productId the product to release stock for
     * @param quantity  how many units to release back
     */
    public synchronized void releaseStock(String productId, int quantity) {
        stockMap.merge(productId, quantity, Integer::sum);

        // Persist back to MongoDB
        productRepository.findById(productId).ifPresent(product -> {
            product.setStock(stockMap.get(productId));
            productRepository.save(product);
        });

        System.out.printf("[INVENTORY] ♻ Released %d unit(s) back for %s%n",
            quantity, productId);
    }

    /**
     * Get current stock for a product (no sync needed — just a read).
     */
    public int getStock(String productId) {
        return stockMap.getOrDefault(productId, 0);
    }

    /**
     * Check if a product has sufficient stock (no sync — read-only).
     */
    public boolean hasStock(String productId, int quantity) {
        return getStock(productId) >= quantity;
    }

    /**
     * Print full inventory status to console (useful for debugging).
     */
    public void printInventoryStatus() {
        System.out.println("\n[INVENTORY] ══ Current Stock Levels ══");
        stockMap.forEach((id, stock) ->
            productRepository.findById(id).ifPresent(p ->
                System.out.printf("  %-35s | Stock: %d%n", p.getName(), stock)
            )
        );
        System.out.println("[INVENTORY] ══════════════════════════\n");
    }
}
