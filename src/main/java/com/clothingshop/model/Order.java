package com.clothingshop.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/**
 * Order model — stored in "orders" MongoDB collection.
 *
 * Tracks the full lifecycle of a customer order:
 *   PENDING → PAID → SHIPPED
 *
 * This is a NEW class that didn't exist before.
 */
@Document(collection = "orders")
public class Order {

    @Id
    private String id;                    // MongoDB auto-generated ID

    private String productId;             // Which product was ordered
    private String productName;           // Product name (snapshot at order time)
    private double price;                 // Price at time of order
    private int    quantity;              // How many units ordered

    // ── Order Status — tracks the lifecycle ──
    // Possible values: "PENDING" → "PAID" → "SHIPPED" → "REJECTED"
    private String status;

    private String rejectionReason;       // Filled if status = "REJECTED"
    private String processedByThread;     // Which worker thread handled this order

    private LocalDateTime createdAt;      // When order was placed
    private LocalDateTime updatedAt;      // Last status update time

    // ── Constructors ──────────────────────────────────────────
    public Order() {}

    public Order(String productId, String productName, double price, int quantity) {
        this.productId   = productId;
        this.productName = productName;
        this.price       = price;
        this.quantity    = quantity;
        this.status      = "PENDING";           // All orders start as PENDING
        this.createdAt   = LocalDateTime.now();
        this.updatedAt   = LocalDateTime.now();
    }

    // ── Getters & Setters ──────────────────────────────────────
    public String getId()                           { return id; }
    public void   setId(String id)                  { this.id = id; }

    public String getProductId()                    { return productId; }
    public void   setProductId(String productId)    { this.productId = productId; }

    public String getProductName()                  { return productName; }
    public void   setProductName(String n)          { this.productName = n; }

    public double getPrice()                        { return price; }
    public void   setPrice(double price)            { this.price = price; }

    public int  getQuantity()                       { return quantity; }
    public void setQuantity(int quantity)           { this.quantity = quantity; }

    public String getStatus()                       { return status; }
    public void   setStatus(String status) {
        this.status    = status;
        this.updatedAt = LocalDateTime.now();       // auto-update timestamp on status change
    }

    public String getRejectionReason()              { return rejectionReason; }
    public void   setRejectionReason(String r)      { this.rejectionReason = r; }

    public String getProcessedByThread()            { return processedByThread; }
    public void   setProcessedByThread(String t)    { this.processedByThread = t; }

    public LocalDateTime getCreatedAt()             { return createdAt; }
    public void          setCreatedAt(LocalDateTime d) { this.createdAt = d; }

    public LocalDateTime getUpdatedAt()             { return updatedAt; }
    public void          setUpdatedAt(LocalDateTime d) { this.updatedAt = d; }

    // ── Helper: total order value ──
    public double getTotalPrice() { return price * quantity; }
}
