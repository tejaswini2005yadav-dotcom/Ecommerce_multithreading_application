# 🛍 DRAPE — Online Clothing Shopping Website

A full-stack clothing store built with **Spring Boot + MongoDB + HTML/CSS/JS**.

---

## 📁 Project Folder Structure

```
clothing-shop/
│
├── backend/                          ← Spring Boot project
│   ├── pom.xml                       ← Maven dependencies
│   └── src/main/
│       ├── java/com/clothingshop/
│       │   ├── ClothingShopApplication.java   ← Main entry point
│       │   ├── model/
│       │   │   └── Product.java               ← MongoDB document model
│       │   ├── repository/
│       │   │   └── ProductRepository.java     ← DB query methods
│       │   ├── service/
│       │   │   └── ProductService.java        ← Business logic
│       │   ├── controller/
│       │   │   └── ProductController.java     ← REST API endpoints
│       │   └── config/
│       │       └── DataLoader.java            ← Auto-loads sample data
│       └── resources/
│           └── application.properties        ← MongoDB config
│
├── frontend/
│   └── index.html                    ← Complete frontend (HTML + CSS + JS)
│
└── database/
    └── sample-data.js                ← MongoDB seed script (optional)
```

---

## ✅ Prerequisites

| Tool        | Version    | Download |
|-------------|------------|----------|
| Java JDK    | 17+        | https://adoptium.net |
| Maven       | 3.8+       | https://maven.apache.org |
| MongoDB     | 6.0+       | https://www.mongodb.com/try/download/community |
| IDE         | Any        | IntelliJ IDEA / Eclipse / VS Code |

---

## 🚀 Step-by-Step Run Instructions

### STEP 1 — Start MongoDB

**Windows:**
```
net start MongoDB
```
Or open Services → find MongoDB → Start

**Mac/Linux:**
```bash
brew services start mongodb-community
# OR
sudo systemctl start mongod
```

**Verify it's running:**
```bash
mongosh
# You should see: connecting to: mongodb://127.0.0.1:27017/
```

---

### STEP 2 — Run the Spring Boot Backend

#### Option A: Using IntelliJ IDEA (Recommended)

1. Open IntelliJ → **File → Open** → select the `backend/` folder
2. Wait for Maven to download dependencies (bottom progress bar)
3. Open `ClothingShopApplication.java`
4. Click the ▶ green **Run** button next to `main()`
5. Look for this in the console:
   ```
   Started ClothingShopApplication in 3.2 seconds
   === Loading sample product data ===
   === 10 sample products loaded successfully! ===
   ```

#### Option B: Using Eclipse

1. **File → Import → Existing Maven Projects** → select `backend/`
2. Right-click project → **Run As → Spring Boot App**

#### Option C: Terminal / Command Line

```bash
cd clothing-shop/backend
mvn spring-boot:run
```

**The API is now running at:** `http://localhost:8080`

---

### STEP 3 — Open the Frontend

Simply open the file in your browser:

```
clothing-shop/frontend/index.html
```

Double-click `index.html` OR drag it into your browser.

> 💡 **No web server needed for the frontend** — it's a plain HTML file!

---

## 🔌 API Endpoints

Once the backend is running, test these in your browser or Postman:

| Method | URL | Description |
|--------|-----|-------------|
| GET | `http://localhost:8080/api/products` | Get all products |
| GET | `http://localhost:8080/api/products/search?name=shirt` | Search by name |
| GET | `http://localhost:8080/api/products/category?type=Men` | Filter by category |
| GET | `http://localhost:8080/api/products/category?type=Women` | Women's products |

---

## 🗄 MongoDB Details

- **Connection:** `localhost:27017`
- **Database:** `clothingdb`
- **Collection:** `products`

View data in MongoDB Compass (GUI):
1. Open MongoDB Compass
2. Connect to: `mongodb://localhost:27017`
3. Open `clothingdb` → `products`

---

## 🎯 How It Works

```
Browser (index.html)
      ↓  fetch("http://localhost:8080/api/products")
ProductController.java
      ↓  productService.getAllProducts()
ProductService.java
      ↓  productRepository.findAll()
ProductRepository.java
      ↓  MongoDB query
MongoDB (clothingdb.products)
      ↑  Returns JSON list of products
Browser renders product cards
```

---

## ⚠️ Troubleshooting

| Problem | Fix |
|---------|-----|
| `Connection refused` on port 8080 | Make sure Spring Boot is running |
| `MongoSocketOpenException` | Start MongoDB first |
| Products not showing | Check browser console (F12) for errors |
| CORS error | Already handled — `@CrossOrigin(origins = "*")` in controller |
| Port 8080 in use | Change `server.port=8081` in `application.properties`, update `API` variable in `index.html` |

---

## 🌟 Features

- Search clothes by name (partial, case-insensitive)
- Filter by Men / Women category
- Auto-loads 10 sample products on first run
- Works in **demo mode** even without the backend running
- "Add to bag" button with toast notification
- Clean, responsive UI — works on mobile too
