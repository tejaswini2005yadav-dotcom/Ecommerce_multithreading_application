// ─────────────────────────────────────────────────────────────────────────────
// Sample product data for MongoDB
//
// HOW TO USE:
//   Option A (Recommended): The Spring Boot app auto-loads this data via
//   DataLoader.java when it starts for the first time.
//
//   Option B (Manual): Run this file in MongoDB Shell:
//     mongosh clothingdb sample-data.js
//
//   Option C: Paste into MongoDB Compass > clothingdb > products > Add Data
// ─────────────────────────────────────────────────────────────────────────────

use("clothingdb");

// Clear existing data (optional — remove this line to keep existing data)
db.products.deleteMany({});

db.products.insertMany([
  {
    name: "Men's Classic White Shirt",
    price: 29.99,
    category: "Men",
    imageUrl: "https://images.unsplash.com/photo-1598300042247-d088f8ab3a91?w=400",
    description: "Crisp white cotton shirt, perfect for office or casual wear."
  },
  {
    name: "Men's Slim Fit Jeans",
    price: 49.99,
    category: "Men",
    imageUrl: "https://images.unsplash.com/photo-1542272604-787c3835535d?w=400",
    description: "Dark blue slim-fit denim jeans for a sharp, modern look."
  },
  {
    name: "Men's Graphic T-Shirt",
    price: 19.99,
    category: "Men",
    imageUrl: "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400",
    description: "Comfortable crew-neck graphic tee for everyday casual wear."
  },
  {
    name: "Men's Chino Pants",
    price: 39.99,
    category: "Men",
    imageUrl: "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=400",
    description: "Versatile khaki chinos suitable for both office and weekend."
  },
  {
    name: "Men's Denim Jacket",
    price: 59.99,
    category: "Men",
    imageUrl: "https://images.unsplash.com/photo-1551537482-f2075a1d41f2?w=400",
    description: "Classic denim jacket — a timeless wardrobe essential."
  },
  {
    name: "Women's Floral Summer Dress",
    price: 44.99,
    category: "Women",
    imageUrl: "https://images.unsplash.com/photo-1572804013427-4d7ca7268217?w=400",
    description: "Light floral midi dress, perfect for warm sunny days."
  },
  {
    name: "Women's High-Waist Jeans",
    price: 54.99,
    category: "Women",
    imageUrl: "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?w=400",
    description: "Trendy high-waist skinny jeans with a flattering silhouette."
  },
  {
    name: "Women's Casual Blazer",
    price: 69.99,
    category: "Women",
    imageUrl: "https://images.unsplash.com/photo-1594938298603-c8148c4b4a17?w=400",
    description: "Smart casual blazer — effortlessly stylish for any occasion."
  },
  {
    name: "Women's Knit Sweater",
    price: 34.99,
    category: "Women",
    imageUrl: "https://images.unsplash.com/photo-1576566588028-4147f3842f27?w=400",
    description: "Cozy oversized knit sweater, perfect for cooler evenings."
  },
  {
    name: "Women's Midi Skirt",
    price: 37.99,
    category: "Women",
    imageUrl: "https://images.unsplash.com/photo-1583496661160-fb5886a0aaaa?w=400",
    description: "Elegant pleated midi skirt — pairs beautifully with any top."
  }
]);

print("✅ Inserted " + db.products.countDocuments() + " products into clothingdb.products");
