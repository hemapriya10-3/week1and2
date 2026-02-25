package problem2;

import java.util.*;
import java.util.concurrent.*;

/**
 * Problem 2: E-commerce Flash Sale Inventory Manager
 * 
 * Manages product inventory during flash sales with concurrent access,
 * preventing overselling while maintaining O(1) performance.
 */
public class InventoryManager {
    private final ConcurrentHashMap<String, AtomicInteger> productStock;
    private final ConcurrentHashMap<String, Queue<Long>> waitingLists;     // FIFO waiting lists
    private final ConcurrentHashMap<String, WaitingListPosition> waitingPositions; // Track position for users
    private final Object lock = new Object();
    
    public InventoryManager() {
        this.productStock = new ConcurrentHashMap<>();
        this.waitingLists = new ConcurrentHashMap<>();
        this.waitingPositions = new ConcurrentHashMap<>();
    }
    
    /**
     * Initialize stock for a product
     */
    public void initializeProduct(String productId, int stock) {
        productStock.put(productId, new AtomicInteger(stock));
        waitingLists.put(productId, new ConcurrentLinkedQueue<>());
    }
    
    /**
     * Check stock level - O(1) operation
     */
    public int checkStock(String productId) {
        AtomicInteger stock = productStock.get(productId);
        return stock != null ? stock.get() : 0;
    }
    
    /**
     * Get formatted stock status
     */
    public String getStockStatus(String productId) {
        int stock = checkStock(productId);
        if (stock <= 0) {
            return "Out of stock (waiting list available)";
        }
        return stock + " units available";
    }
    
    /**
     * Purchase item - thread-safe O(1) operation
     */
    public PurchaseResult purchaseItem(String productId, long userId) {
        AtomicInteger stock = productStock.get(productId);
        if (stock == null) {
            return new PurchaseResult(false, "Product not found", -1);
        }
        
        // Try to decrement stock
        int currentStock = stock.getAndDecrement();
        if (currentStock > 0) {
            return new PurchaseResult(true, "Purchase successful", stock.get());
        } else {
            // Add to waiting list (FIFO)
            Queue<Long> waitingList = waitingLists.get(productId);
            if (waitingList != null) {
                waitingList.offer(userId);
                int position = waitingList.size();
                waitingPositions.put(productId + "_" + userId, 
                    new WaitingListPosition(productId, userId, position));
                return new PurchaseResult(false, "Added to waiting list", position);
            }
        }
        
        return new PurchaseResult(false, "Out of stock", -1);
    }
    
    /**
     * Handle item return and promote from waiting list
     */
    public void returnItem(String productId) {
        AtomicInteger stock = productStock.get(productId);
        if (stock != null) {
            stock.incrementAndGet();
            
            // Promote next customer from waiting list
            Queue<Long> waitingList = waitingLists.get(productId);
            if (waitingList != null && !waitingList.isEmpty()) {
                Long userId = waitingList.poll();
                System.out.println("Promoting customer " + userId + " from waiting list");
            }
        }
    }
    
    /**
     * Get waiting list position for a user
     */
    public int getWaitingListPosition(String productId, long userId) {
        Queue<Long> waitingList = waitingLists.get(productId);
        if (waitingList == null) return -1;
        
        int position = 0;
        for (Long id : waitingList) {
            position++;
            if (id == userId) {
                return position;
            }
        }
        return -1;
    }
    
    /**
     * Get waiting list size
     */
    public int getWaitingListSize(String productId) {
        Queue<Long> waitingList = waitingLists.get(productId);
        return waitingList != null ? waitingList.size() : 0;
    }
    
    /**
     * Get all waiting customer IDs
     */
    public List<Long> getWaitingCustomers(String productId) {
        Queue<Long> waitingList = waitingLists.get(productId);
        return waitingList != null ? new ArrayList<>(waitingList) : new ArrayList<>();
    }
    
    /**
     * Result class for purchase operations
     */
    public static class PurchaseResult {
        public boolean success;
        public String message;
        public int detail; // Remaining stock or waiting position
        
        public PurchaseResult(boolean success, String message, int detail) {
            this.success = success;
            this.message = message;
            this.detail = detail;
        }
        
        @Override
        public String toString() {
            if (success) {
                return message + ", " + detail + " units remaining";
            } else if (detail > 0) {
                return message + ", position #" + detail;
            } else {
                return message;
            }
        }
    }
    
    /**
     * Waiting list position tracker
     */
    public static class WaitingListPosition {
        public String productId;
        public long userId;
        public int position;
        
        public WaitingListPosition(String productId, long userId, int position) {
            this.productId = productId;
            this.userId = userId;
            this.position = position;
        }
    }
}
