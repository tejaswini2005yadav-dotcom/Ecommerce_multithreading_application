package com.clothingshop.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Product model mapped to "products" MongoDB collection.
 * NEW: Added 'stock' field for inventory management.
 */
@Document(collection = "products")
public class Product {

    @Id
    private String id;
    private String name;
    private double price;
    private String category;
    private String imageUrl;
    private String description;

    // ── NEW: stock quantity available for purchase ──
    private int stock;        // e.g. 10 means 10 units available

    // ── Constructors ──────────────────────────────────────────
    public Product() {}

    public Product(String name, double price, String category,
                   String imageUrl, String description, int stock) {
        this.name        = name;
        this.price       = price;
        this.category    = category;
        this.imageUrl    = imageUrl;
        this.description = description;
        this.stock       = stock;   // NEW
    }

    // ── Getters & Setters ──────────────────────────────────────
    public String getId()                    { return id; }
    public void   setId(String id)           { this.id = id; }

    public String getName()                  { return name; }
    public void   setName(String name)       { this.name = name; }

    public double getPrice()                 { return price; }
    public void   setPrice(double price)     { this.price = price; }

    public String getCategory()              { return category; }
    public void   setCategory(String cat)    { this.category = cat; }

    public String getImageUrl()              { return imageUrl; }
    public void   setImageUrl(String url)    { this.imageUrl = url; }

    public String getDescription()           { return description; }
    public void   setDescription(String d)   { this.description = d; }

    public int  getStock()                   { return stock; }
    public void setStock(int stock)          { this.stock = stock; }
}
