package problem6;

/**
 * Demo for Problem 6: Distributed Rate Limiter for API Gateway
 */
public class Problem6Demo {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Problem 6: Distributed Rate Limiter ===\n");
        
        RateLimiter limiter = new RateLimiter(1000);  // 1000 requests per hour per client
        
        // Test 1: Single client basic checks
        System.out.println("Test 1: Single Client Rate Limit Checks");
        limiter.initializeClient("abc123");
        
        for (int i = 1; i <= 5; i++) {
            RateLimiter.RateLimitResult result = limiter.checkRateLimit("abc123");
            System.out.println("Request " + i + ": " + result);
        }
        
        System.out.println("Status: " + limiter.getClientStatus("abc123") + "\n");
        
        // Test 2: Multiple clients
        System.out.println("Test 2: Multiple Clients with Different Limits");
        limiter.initializeClient("client_1", 100);
        limiter.initializeClient("client_2", 500);
        limiter.initializeClient("client_3", 1000);
        
        // Consume tokens for each client
        for (int i = 0; i < 10; i++) {
            limiter.checkRateLimit("client_1");
            limiter.checkRateLimit("client_2");
            limiter.checkRateLimit("client_3");
        }
        
        System.out.println("After 10 requests each:");
        System.out.println("  " + limiter.getClientStatus("client_1"));
        System.out.println("  " + limiter.getClientStatus("client_2"));
        System.out.println("  " + limiter.getClientStatus("client_3") + "\n");
        
        // Test 3: Exceeding limit
        System.out.println("Test 3: Exceeding Rate Limit");
        RateLimiter limiter2 = new RateLimiter(10);  // Low limit for demo
        
        // Consume all tokens
        for (int i = 0; i < 10; i++) {
            RateLimiter.RateLimitResult result = limiter2.checkRateLimit("user_123");
            if (!result.allowed) {
                System.out.println("Limit exceeded at request " + (i + 1));
                System.out.println("Response: " + result);
                break;
            }
        }
        
        // Try to exceed
        RateLimiter.RateLimitResult denied = limiter2.checkRateLimit("user_123");
        System.out.println("Further request: " + denied + "\n");
        
        // Test 4: Multi-token consumption
        System.out.println("Test 4: Multi-Token Consumption");
        RateLimiter limiter3 = new RateLimiter(100);
        limiter3.initializeClient("video_stream");
        
        System.out.println("Initial: " + limiter3.getClientStatus("video_stream"));
        System.out.println("Request 5 tokens: " + limiter3.checkRateLimit("video_stream", 5));
        System.out.println("Request 10 tokens: " + limiter3.checkRateLimit("video_stream", 10));
        System.out.println("Final: " + limiter3.getClientStatus("video_stream") + "\n");
        
        // Test 5: Performance test
        System.out.println("Test 5: High-Concurrency Performance Test");
        RateLimiter performanceLimiter = new RateLimiter(100000);
        
        int numThreads = 100;
        int checksPerThread = 1000;
        Thread[] threads = new Thread[numThreads];
        
        long startTime = System.currentTimeMillis();
        
        for (int t = 0; t < numThreads; t++) {
            final int threadId = t;
            threads[t] = new Thread(() -> {
                String clientId = "client_" + (threadId % 10);  // 10 different clients
                for (int i = 0; i < checksPerThread; i++) {
                    performanceLimiter.checkRateLimit(clientId);
                }
            });
            threads[t].start();
        }
        
        for (Thread t : threads) {
            t.join();
        }
        
        long endTime = System.currentTimeMillis();
        int totalChecks = numThreads * checksPerThread;
        
        System.out.println("Performed " + totalChecks + " rate limit checks");
        System.out.println("Time taken: " + (endTime - startTime) + " ms");
        System.out.println("Checks per second: " + 
            ((totalChecks * 1000) / (endTime - startTime)) + "\n");
        
        // Test 6: Reset functionality
        System.out.println("Test 6: Client Reset Functionality");
        limiter.resetClient("abc123");
        System.out.println("After reset: " + limiter.getClientStatus("abc123") + "\n");
        
        // Test 7: All client statuses
        System.out.println("Test 7: All Connected Clients");
        System.out.println("Connected clients: " + 
            performanceLimiter.getAllClientStatuses().stream()
                .map(cs -> cs.clientId)
                .distinct()
                .toList());
    }
}
