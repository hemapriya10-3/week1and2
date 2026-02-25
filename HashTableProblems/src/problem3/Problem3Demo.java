package problem3;

/**
 * Demo for Problem 3: DNS Cache with TTL
 */
public class Problem3Demo {
    public static void main(String[] args) throws InterruptedException {
        DNSCache cache = new DNSCache(100);
        
        System.out.println("=== Problem 3: DNS Cache with TTL ===\n");
        
        // Test 1: Cache miss followed by hit
        System.out.println("Test 1: Cache Miss and Hit");
        String result1 = cache.resolve("google.com");
        System.out.println("resolve(\"google.com\") => Cache MISS, querying upstream...");
        String ip = cache.queryAndCache("google.com", 300);
        System.out.println("Cached: google.com → " + ip + " (TTL: 300s)\n");
        
        result1 = cache.resolve("google.com");
        System.out.println("resolve(\"google.com\") => " + result1 + "\n");
        
        // Test 2: Multiple domains
        System.out.println("Test 2: Caching Multiple Domains");
        cache.queryAndCache("github.com", 300);
        cache.queryAndCache("stackoverflow.com", 600);
        cache.queryAndCache("amazon.com", 450);
        
        System.out.println("github.com → " + cache.resolve("github.com"));
        System.out.println("stackoverflow.com → " + cache.resolve("stackoverflow.com"));
        System.out.println("amazon.com → " + cache.resolve("amazon.com"));
        
        // Test 3: TTL expiration
        System.out.println("\nTest 3: TTL Expiration");
        cache.clearCache();
        cache.queryAndCache("test.com", 2);  // 2 second TTL
        System.out.println("Cached test.com with 2s TTL");
        System.out.println("Immediate lookup: " + cache.resolve("test.com"));
        
        System.out.println("\nWaiting 3 seconds for TTL to expire...");
        Thread.sleep(3000);
        
        System.out.println("After 3 seconds: " + cache.resolve("test.com"));
        System.out.println("(Cache expired, would query upstream DNS)\n");
        
        // Test 4: Cache statistics
        System.out.println("Test 4: Cache Statistics");
        cache.clearCache();
        cache.cacheHits = 0;
        cache.cacheMisses = 0;
        
        cache.queryAndCache("site1.com", 300);
        cache.queryAndCache("site2.com", 300);
        cache.queryAndCache("site3.com", 300);
        
        // Generate hits and misses
        cache.resolve("site1.com");  // HIT
        cache.resolve("site1.com");  // HIT
        cache.resolve("site2.com");  // HIT
        cache.resolve("site4.com");  // MISS
        cache.queryAndCache("site4.com", 300);
        cache.resolve("site4.com");  // HIT
        
        System.out.println("Cache Statistics: " + cache.getCacheStats() + "\n");
        
        // Test 5: Concurrent lookups
        System.out.println("Test 5: Concurrent Lookups Performance");
        cache.clearCache();
        cache.cacheHits = 0;
        cache.cacheMisses = 0;
        
        cache.queryAndCache("api.example.com", 300);
        
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 10000; i++) {
            cache.resolve("api.example.com");
        }
        long endTime = System.currentTimeMillis();
        
        System.out.println("10,000 cache lookups completed in " + 
            (endTime - startTime) + " ms");
        long avgTime = (endTime - startTime) / 10000;
        System.out.println("Average lookup time: " + avgTime + " ms");
        System.out.println("Cache Statistics: " + cache.getCacheStats());
        
        // Test 6: TTL remaining
        System.out.println("\nTest 6: Remaining TTL Information");
        cache.clearCache();
        cache.queryAndCache("example.com", 60);
        
        DNSCache.DNSEntry entry = cache.getCacheEntry("example.com");
        if (entry != null) {
            System.out.println("Domain: " + entry.domain);
            System.out.println("IP: " + entry.ipAddress);
            System.out.println("TTL Remaining: " + entry.getRemainingTTL() + " seconds");
        }
        
        cache.shutdown();
        System.out.println("\nDemo completed.");
    }
}
