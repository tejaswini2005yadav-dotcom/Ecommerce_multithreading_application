package com.clothingshop.controller;

import com.clothingshop.model.Order;
import com.clothingshop.service.OrderProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Order operations.
 *
 * Endpoints:
 *   POST /api/orders                      → Place a new order
 *   GET  /api/orders                      → Get all orders
 *   GET  /api/orders/{id}                 → Get single order by ID
 *   GET  /api/orders/status/{status}      → Get orders by status
 *   GET  /api/orders/stock/{productId}    → Get current stock for a product
 */
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderProcessingService orderProcessingService;

    /**
     * POST /api/orders
     * Place a new order. Body: { "productId": "...", "quantity": 2 }
     *
     * Flow:
     *   1. Validates product exists
     *   2. Quick stock check
     *   3. Saves order as PENDING to MongoDB
     *   4. Puts order in BlockingQueue for a worker thread
     *   5. Returns immediately — processing happens in background
     */
    @PostMapping
    public ResponseEntity<?> placeOrder(@RequestBody Map<String, Object> body) {
        try {
            String productId = (String) body.get("productId");
            int quantity     = (int)    body.get("quantity");

            if (productId == null || quantity <= 0) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "productId and quantity (> 0) are required"));
            }

            Order order = orderProcessingService.placeOrder(productId, quantity);

            return ResponseEntity.ok(Map.of(
                "message",   "Order placed successfully! Processing in background.",
                "orderId",   order.getId(),
                "product",   order.getProductName(),
                "quantity",  order.getQuantity(),
                "total",     String.format("$%.2f", order.getTotalPrice()),
                "status",    order.getStatus()   // "PENDING"
            ));

        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/orders
     * Returns all orders, newest first.
     * Use this to see the full order history with status updates.
     */
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderProcessingService.getAllOrders());
    }

    /**
     * GET /api/orders/{id}
     * Returns a single order by its MongoDB ID.
     * Poll this endpoint to check if an order moved from PENDING → SHIPPED.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable String id) {
        try {
            Order order = orderProcessingService.getOrderById(id);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/orders/status/{status}
     * Filter orders by status: PENDING, PAID, SHIPPED, or REJECTED
     *
     * Examples:
     *   /api/orders/status/PENDING   → all pending orders
     *   /api/orders/status/SHIPPED   → all completed orders
     *   /api/orders/status/REJECTED  → all rejected orders
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(
            @PathVariable String status) {
        return ResponseEntity.ok(
            orderProcessingService.getOrdersByStatus(status.toUpperCase()));
    }

    /**
     * GET /api/orders/stock/{productId}
     * Returns current in-memory stock level for a product.
     * Useful for frontend to show live stock count.
     */
    @GetMapping("/stock/{productId}")
    public ResponseEntity<?> getStock(@PathVariable String productId) {
        int stock = orderProcessingService.getStock(productId);
        return ResponseEntity.ok(Map.of(
            "productId", productId,
            "stock",     stock,
            "available", stock > 0
        ));
    }
}
