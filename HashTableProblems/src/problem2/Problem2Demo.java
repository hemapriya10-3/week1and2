package problem2;

/**
 * Demo for Problem 2: E-commerce Flash Sale Inventory Manager
 */
public class Problem2Demo {
    public static void main(String[] args) {
        InventoryManager manager = new InventoryManager();
        
        // Initialize products with limited stock
        manager.initializeProduct("IPHONE15_256GB", 100);
        manager.initializeProduct("SAMSUNG_S24", 50);
        
        System.out.println("=== Problem 2: E-commerce Flash Sale Inventory Manager ===\n");
        
        // Test stock checks
        System.out.println("Initial Stock Levels:");
        System.out.println("checkStock(\"IPHONE15_256GB\") → " + 
            manager.getStockStatus("IPHONE15_256GB"));
        System.out.println("checkStock(\"SAMSUNG_S24\") → " + 
            manager.getStockStatus("SAMSUNG_S24"));
        
        // Simulate purchases
        System.out.println("\nSimulating purchases:");
        System.out.println("purchaseItem(\"IPHONE15_256GB\", userId=12345) → " + 
            manager.purchaseItem("IPHONE15_256GB", 12345L));
        System.out.println("purchaseItem(\"IPHONE15_256GB\", userId=67890) → " + 
            manager.purchaseItem("IPHONE15_256GB", 67890L));
        System.out.println("Current stock: " + 
            manager.checkStock("IPHONE15_256GB") + " units");
        
        // Simulate mass purchases depleting stock
        System.out.println("\nMass purchase simulation (97 units):");
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 97; i++) {
            manager.purchaseItem("IPHONE15_256GB", 1000L + i);
        }
        long endTime = System.currentTimeMillis();
        System.out.println("Processed 97 purchases in " + (endTime - startTime) + " ms");
        System.out.println("Remaining stock: " + manager.checkStock("IPHONE15_256GB"));
        
        // Test overflow to waiting list
        System.out.println("\nTesting waiting list functionality:");
        InventoryManager.PurchaseResult result1 = manager.purchaseItem("IPHONE15_256GB", 99999L);
        System.out.println("purchaseItem(\"IPHONE15_256GB\", userId=99999) → " + result1);
        
        InventoryManager.PurchaseResult result2 = manager.purchaseItem("IPHONE15_256GB", 88888L);
        System.out.println("purchaseItem(\"IPHONE15_256GB\", userId=88888) → " + result2);
        
        InventoryManager.PurchaseResult result3 = manager.purchaseItem("IPHONE15_256GB", 77777L);
        System.out.println("purchaseItem(\"IPHONE15_256GB\", userId=77777) → " + result3);
        
        System.out.println("\nWaiting List Information:");
        System.out.println("Waiting list size: " + 
            manager.getWaitingListSize("IPHONE15_256GB"));
        System.out.println("Waiting list position for userId 99999: " + 
            manager.getWaitingListPosition("IPHONE15_256GB", 99999L));
        System.out.println("Waiting list position for userId 88888: " + 
            manager.getWaitingListPosition("IPHONE15_256GB", 88888L));
        
        System.out.println("\nWaiting customers: " + 
            manager.getWaitingCustomers("IPHONE15_256GB"));
        
        // Test return and promotion
        System.out.println("\nTesting item return and promotion:");
        System.out.println("returnItem(\"IPHONE15_256GB\")");
        manager.returnItem("IPHONE15_256GB");
        System.out.println("Stock after return: " + 
            manager.checkStock("IPHONE15_256GB"));
        System.out.println("Waiting list size after promotion: " + 
            manager.getWaitingListSize("IPHONE15_256GB"));
        
        // Concurrent stress test
        System.out.println("\nConcurrent stress test (1000 threads, 5000 operations):");
        int numThreads = 1000;
        Thread[] threads = new Thread[numThreads];
        
        manager.initializeProduct("STRESS_TEST", 5000);
        
        long stressStart = System.currentTimeMillis();
        for (int i = 0; i < numThreads; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 5; j++) {
                    manager.purchaseItem("STRESS_TEST", threadId * 5L + j);
                }
            });
            threads[i].start();
        }
        
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        long stressEnd = System.currentTimeMillis();
        System.out.println("Completed in " + (stressEnd - stressStart) + " ms");
        System.out.println("Remaining stock: " + manager.checkStock("STRESS_TEST"));
        System.out.println("Waiting list: " + manager.getWaitingListSize("STRESS_TEST"));
    }
}
