package com.clothingshop.service;

import com.clothingshop.inventory.InventoryManager;
import com.clothingshop.model.Order;
import com.clothingshop.model.Product;
import com.clothingshop.repository.OrderRepository;
import com.clothingshop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;

/**
 * ORDER PROCESSING SERVICE — Fixed version with proper MongoDB saving
 */
@Service
public class OrderProcessingService {

    @Autowired
    private OrderRepository    orderRepository;
    @Autowired
    private ProductRepository  productRepository;
    @Autowired
    private InventoryManager   inventoryManager;

    private final BlockingQueue<Order> orderQueue = new LinkedBlockingQueue<>(20);
    private final ExecutorService workerPool = Executors.newFixedThreadPool(3);
    private volatile boolean workersRunning = false;

    public void startWorkers() {
        if (workersRunning) return;
        workersRunning = true;
        System.out.println("\n[ORDER-SYSTEM] ══ Starting 3 Worker Threads ══");
        for (int i = 1; i <= 3; i++) {
            final String workerName = "Worker-" + i;
            workerPool.submit(() -> runWorker(workerName));
            System.out.println("[ORDER-SYSTEM] 🟢 " + workerName + " started");
        }
        System.out.println("[ORDER-SYSTEM] ══ All workers running ══\n");
    }

    /**
     * PRODUCER: Place order
     */
    public Order placeOrder(String productId, int quantity) throws Exception {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new Exception("Product not found: " + productId));

        if (!inventoryManager.hasStock(productId, quantity)) {
            throw new Exception("Insufficient stock. Available: " + inventoryManager.getStock(productId));
        }

        // Create order with PENDING status
        Order order = new Order(productId, product.getName(), product.getPrice(), quantity);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        // SAVE to MongoDB FIRST
        Order savedOrder = orderRepository.save(order);
        System.out.printf("%n[PRODUCER] ✅ Order placed: %s x%d | OrderID: %s%n",
            product.getName(), quantity, savedOrder.getId());

        // Put in queue for worker to process
        boolean queued = orderQueue.offer(savedOrder, 5, TimeUnit.SECONDS);
        if (!queued) {
            savedOrder.setStatus("REJECTED");
            savedOrder.setRejectionReason("System busy — queue full");
            orderRepository.save(savedOrder);
            throw new Exception("Order queue is full");
        }

        return savedOrder;
    }

    /**
     * CONSUMER: Worker thread loop
     */
    private void runWorker(String workerName) {
        System.out.printf("[%s] Waiting for orders...%n", workerName);
        while (workersRunning) {
            try {
                Order order = orderQueue.poll(2, TimeUnit.SECONDS);
                if (order == null) continue;
                processOrder(order, workerName);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.printf("[%s] Interrupted%n", workerName);
                break;
            }
        }
    }

    /**
     * Process order: PENDING → PAID → SHIPPED
     */
    private void processOrder(Order order, String workerName) {
        System.out.printf("%n[%s] 📦 Processing: %s x%d | ID: %s%n",
            workerName, order.getProductName(), order.getQuantity(), order.getId());

        try {
            // Stage 1: Check inventory (synchronized)
            System.out.printf("[%s] 🔍 Checking inventory...%n", workerName);
            Thread.sleep(500);

            boolean reserved = inventoryManager.reserveStock(
                order.getProductId(), order.getQuantity(), workerName);

            if (!reserved) {
                order.setStatus("REJECTED");
                order.setRejectionReason("Insufficient stock at processing time");
                order.setProcessedByThread(workerName);
                order.setUpdatedAt(LocalDateTime.now());
                orderRepository.save(order);
                System.out.printf("[%s] ❌ REJECTED: %s%n", workerName, order.getId());
                return;
            }

            // Stage 2: Payment processing
            System.out.printf("[%s] 💳 Processing payment...%n", workerName);
            Thread.sleep(800);

            // IMPORTANT: Generate bill BEFORE marking as PAID
            String billNumber = "BILL-" + System.currentTimeMillis();
            double totalAmount = order.getPrice() * order.getQuantity();
            
            order.setStatus("PAID");
            order.setProcessedByThread(workerName);
            order.setUpdatedAt(LocalDateTime.now());
            // Store bill info in rejection reason field (temporary solution)
            order.setRejectionReason(String.format("Bill: %s | Amount: $%.2f | Payment approved", 
                billNumber, totalAmount));
            orderRepository.save(order);
            
            System.out.printf("[%s] ✅ PAID | Bill: %s | Amount: $%.2f%n",
                workerName, billNumber, totalAmount);

            // Stage 3: Shipping
            System.out.printf("[%s] 🚚 Shipping...%n", workerName);
            Thread.sleep(600);

            order.setStatus("SHIPPED");
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);
            
            System.out.printf("[%s] 📬 SHIPPED: %s | Total: $%.2f%n%n",
                workerName, order.getId(), order.getTotalPrice());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            inventoryManager.releaseStock(order.getProductId(), order.getQuantity());
            order.setStatus("REJECTED");
            order.setRejectionReason("Processing interrupted");
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);
        }
    }

    // ── Query Methods ──
    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status.toUpperCase());
    }

    public Order getOrderById(String orderId) throws Exception {
        return orderRepository.findById(orderId)
            .orElseThrow(() -> new Exception("Order not found: " + orderId));
    }

    public int getStock(String productId) {
        return inventoryManager.getStock(productId);
    }

    public void printInventory() {
        inventoryManager.printInventoryStatus();
    }

    public void stopWorkers() {
        workersRunning = false;
        workerPool.shutdown();
        System.out.println("[ORDER-SYSTEM] 🔴 All workers stopped.");
    }
}
