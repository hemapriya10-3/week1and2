package problem3;

import java.util.*;
import java.util.concurrent.*;

/**
 * Problem 3: DNS Cache with TTL (Time To Live)
 * 
 * Implements a DNS caching system with TTL-based expiration,
 * LRU eviction, and cache hit/miss statistics.
 */
public class DNSCache {
    
    private final ConcurrentHashMap<String, DNSEntry> cache;
    private final ConcurrentHashMap<String, Integer> hitStats;  // Track hits/misses
    private final int maxCacheSize;
    private volatile long cacheHits = 0;
    private volatile long cacheMisses = 0;
    private final ScheduledExecutorService cleanupExecutor;
    
    public DNSCache(int maxCacheSize) {
        this.cache = new ConcurrentHashMap<>();
        this.hitStats = new ConcurrentHashMap<>();
        this.maxCacheSize = maxCacheSize;
        this.cleanupExecutor = Executors.newScheduledThreadPool(1);
        
        // Start background cleanup thread
        startCleanupTask();
    }
    
    /**
     * DNS Entry class with TTL support
     */
    public static class DNSEntry {
        public String domain;
        public String ipAddress;
        public long timestamp;
        public int ttl;  // Time to live in seconds
        
        public DNSEntry(String domain, String ipAddress, int ttl) {
            this.domain = domain;
            this.ipAddress = ipAddress;
            this.timestamp = System.currentTimeMillis();
            this.ttl = ttl;
        }
        
        /**
         * Check if entry has expired
         */
        public boolean isExpired() {
            long ageInSeconds = (System.currentTimeMillis() - timestamp) / 1000;
            return ageInSeconds > ttl;
        }
        
        /**
         * Get remaining TTL in seconds
         */
        public int getRemainingTTL() {
            long ageInSeconds = (System.currentTimeMillis() - timestamp) / 1000;
            int remaining = ttl - (int)ageInSeconds;
            return Math.max(0, remaining);
        }
        
        @Override
        public String toString() {
            return ipAddress + " (TTL: " + getRemainingTTL() + "s)";
        }
    }
    
    /**
     * Resolve domain to IP address with cache lookup
     * Returns null if cache miss or entry expired
     */
    public synchronized String resolve(String domain) {
        DNSEntry entry = cache.get(domain);
        
        if (entry != null && !entry.isExpired()) {
            // Cache HIT
            cacheHits++;
            hitStats.merge(domain, 1, Integer::sum);
            System.out.println("Cache HIT: " + domain);
            return entry.ipAddress;
        } else if (entry != null) {
            // Entry expired, remove it
            cache.remove(domain);
        }
        
        // Cache MISS
        cacheMisses++;
        System.out.println("Cache MISS: " + domain + " - Querying upstream DNS");
        return null;
    }
    
    /**
     * Add entry to cache (simulating upstream DNS query)
     */
    public void addToCache(String domain, String ipAddress, int ttlSeconds) {
        if (cache.size() >= maxCacheSize) {
            evictOldest();
        }
        
        cache.put(domain, new DNSEntry(domain, ipAddress, ttlSeconds));
    }
    
    /**
     * Simulate upstream DNS query and cache result
     */
    public String queryAndCache(String domain, int ttlSeconds) {
        String ip = simulateUpstreamQuery(domain);
        addToCache(domain, ip, ttlSeconds);
        return ip;
    }
    
    /**
     * Simulate upstream DNS server query
     */
    private String simulateUpstreamQuery(String domain) {
        // Simulate DNS lookup delay
        try {
            Thread.sleep(10);  // Simulate network latency
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Return mock IP based on domain
        Map<String, String> dnsRecords = Map.of(
            "google.com", "172.217.14.206",
            "github.com", "140.82.113.3",
            "stackoverflow.com", "151.101.1.69",
            "amazon.com", "13.224.165.98"
        );
        
        return dnsRecords.getOrDefault(domain, "192.0.2." + (Math.random() * 254 + 1));
    }
    
    /**
     * Evict oldest entry (simple LRU approach)
     */
    private void evictOldest() {
        cache.entrySet().stream()
            .min(Comparator.comparingLong(e -> e.getValue().timestamp))
            .ifPresent(entry -> cache.remove(entry.getKey()));
    }
    
    /**
     * Start background cleanup task to remove expired entries
     */
    private void startCleanupTask() {
        cleanupExecutor.scheduleAtFixedRate(this::cleanupExpiredEntries, 
            1, 1, TimeUnit.SECONDS);
    }
    
    /**
     * Remove expired entries from cache
     */
    public void cleanupExpiredEntries() {
        cache.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }
    
    /**
     * Get cache statistics
     */
    public CacheStats getCacheStats() {
        long total = cacheHits + cacheMisses;
        double hitRate = total > 0 ? (double) cacheHits / total * 100 : 0;
        
        return new CacheStats(cacheHits, cacheMisses, hitRate, cache.size());
    }
    
    /**
     * Cache statistics class
     */
    public static class CacheStats {
        public long hits;
        public long misses;
        public double hitRate;
        public int entriesInCache;
        
        public CacheStats(long hits, long misses, double hitRate, int entries) {
            this.hits = hits;
            this.misses = misses;
            this.hitRate = hitRate;
            this.entriesInCache = entries;
        }
        
        @Override
        public String toString() {
            return String.format("Hit Rate: %.1f%%, Hits: %d, Misses: %d, Entries: %d",
                hitRate, hits, misses, entriesInCache);
        }
    }
    
    /**
     * Clear cache
     */
    public void clearCache() {
        cache.clear();
    }
    
    /**
     * Get cache entry
     */
    public DNSEntry getCacheEntry(String domain) {
        return cache.get(domain);
    }
    
    /**
     * Shutdown cleanup executor
     */
    public void shutdown() {
        cleanupExecutor.shutdown();
    }
}
