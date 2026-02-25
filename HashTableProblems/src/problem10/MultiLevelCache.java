package problem10;

import java.util.*;

/**
 * Problem 10: Multi-Level Cache System with Hash Tables
 * 
 * Implements a 3-level cache hierarchy (L1: Memory, L2: SSD, L3: Database)
 * with LRU eviction and automatic promotion based on access patterns.
 */
public class MultiLevelCache {
    
    /**
     * Video data
     */
    public static class VideoData {
        public String videoId;
        public byte[] data;
        public int size;  // in MB
        
        public VideoData(String videoId, byte[] data, int size) {
            this.videoId = videoId;
            this.data = data;
            this.size = size;
        }
    }
    
    /**
     * Cache statistics
     */
    public static class CacheStats {
        public long hits;
        public long misses;
        public double hitRate;
        public double avgAccessTime;
        
        public CacheStats(long hits, long misses, double avgTime) {
            this.hits = hits;
            this.misses = misses;
            this.hitRate = (hits + misses > 0) ? (double)hits / (hits + misses) * 100 : 0;
            this.avgAccessTime = avgTime;
        }
        
        @Override
        public String toString() {
            return String.format("Hits: %d, Misses: %d, Rate: %.1f%%, Avg Time: %.2f ms",
                hits, misses, hitRate, avgAccessTime);
        }
    }
    
    /**
     * LRU Cache implementation
     */
    private static class LRUCache {
        private final LinkedHashMap<String, VideoData> cache;
        private final int maxSize;
        
        public LRUCache(int maxSize) {
            this.maxSize = maxSize;
            // LinkedHashMap with access-order
            this.cache = new LinkedHashMap<String, VideoData>(16, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry eldest) {
                    return size() > maxSize;
                }
            };
        }
        
        public VideoData get(String key) {
            return cache.get(key);
        }
        
        public void put(String key, VideoData value) {
            cache.put(key, value);
        }
        
        public boolean containsKey(String key) {
            return cache.containsKey(key);
        }
        
        public int size() {
            return cache.size();
        }
        
        public void clear() {
            cache.clear();
        }
    }
    
    private final LRUCache l1Cache;  // In-memory: 10,000 videos
    private final HashMap<String, String> l2Cache;  // SSD mapping: 100,000 videos
    private final HashMap<String, Integer> accessCount;  // Track access frequency
    private final HashMap<String, Long> lastAccessTime;  // Track last access
    
    private long l1Hits = 0;
    private long l1Misses = 0;
    private long l2Hits = 0;
    private long l2Misses = 0;
    private long l3Hits = 0;
    
    private double l1AvgTime = 0;
    private double l2AvgTime = 5;   // SSD access ~5ms
    private double l3AvgTime = 150; // DB access ~150ms
    
    private final int promotionThreshold = 5;  // Promote after 5 accesses
    
    public MultiLevelCache() {
        this.l1Cache = new LRUCache(10000);
        this.l2Cache = new HashMap<>();
        this.accessCount = new HashMap<>();
        this.lastAccessTime = new HashMap<>();
    }
    
    /**
     * Get video from cache hierarchy
     */
    public VideoData getVideo(String videoId) {
        long startTime = System.currentTimeMillis();
        
        // L1 Check
        VideoData video = l1Cache.get(videoId);
        if (video != null) {
            l1Hits++;
            updateAccessStats(videoId);
            long duration = System.currentTimeMillis() - startTime;
            l1AvgTime = (l1AvgTime + duration) / 2;
            return video;
        }
        
        l1Misses++;
        
        // L2 Check
        if (l2Cache.containsKey(videoId)) {
            l2Hits++;
            System.out.println("L2 Cache HIT: " + videoId + " (5ms)");
            
            // Simulate loading from SSD
            video = loadFromSSD(videoId);
            
            // Check if should promote to L1
            int accesses = accessCount.getOrDefault(videoId, 1);
            if (accesses >= promotionThreshold) {
                System.out.println("Promoting " + videoId + " to L1 (access count: " + accesses + ")");
                l1Cache.put(videoId, video);
            }
            
            updateAccessStats(videoId);
            long duration = System.currentTimeMillis() - startTime;
            l2AvgTime = (l2AvgTime + duration) / 2;
            
            return video;
        }
        
        l2Misses++;
        
        // L3 Check (Database)
        System.out.println("L2 Cache MISS: " + videoId + " - Querying L3 (Database)");
        l3Hits++;
        video = loadFromDatabase(videoId);
        
        if (video != null) {
            // Add to L2
            l2Cache.put(videoId, videoId + "_ssd_path");
            
            // Add to L1
            l1Cache.put(videoId, video);
            
            updateAccessStats(videoId);
        }
        
        long duration = System.currentTimeMillis() - startTime;
        l3AvgTime = (l3AvgTime + duration) / 2;
        
        return video;
    }
    
    /**
     * Update access statistics
     */
    private void updateAccessStats(String videoId) {
        accessCount.merge(videoId, 1, Integer::sum);
        lastAccessTime.put(videoId, System.currentTimeMillis());
    }
    
    /**
     * Simulate loading from SSD
     */
    private VideoData loadFromSSD(String videoId) {
        try {
            Thread.sleep(5);  // Simulate SSD latency
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return new VideoData(videoId, new byte[1024], 1);
    }
    
    /**
     * Simulate loading from database
     */
    private VideoData loadFromDatabase(String videoId) {
        try {
            Thread.sleep(150);  // Simulate DB latency
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("L3 Database HIT: " + videoId + " (150ms) - Added to L2 and L1");
        return new VideoData(videoId, new byte[1024], 1);
    }
    
    /**
     * Add video to system (simulates upload)
     */
    public void addVideo(String videoId, VideoData video) {
        l1Cache.put(videoId, video);
        accessCount.put(videoId, 0);
        lastAccessTime.put(videoId, System.currentTimeMillis());
    }
    
    /**
     * Get L1 statistics
     */
    public CacheStats getL1Stats() {
        return new CacheStats(l1Hits, l1Misses, l1AvgTime);
    }
    
    /**
     * Get L2 statistics
     */
    public CacheStats getL2Stats() {
        return new CacheStats(l2Hits, l2Misses, l2AvgTime);
    }
    
    /**
     * Get L3 statistics
     */
    public CacheStats getL3Stats() {
        return new CacheStats(l3Hits, l2Misses, l3AvgTime);  // L3 always hit if in system
    }
    
    /**
     * Get overall statistics
     */
    public String getOverallStatistics() {
        long totalHits = l1Hits + l2Hits + l3Hits;
        long totalMisses = l1Misses + l2Misses;
        double overallHitRate = (totalHits + totalMisses > 0) ? 
            (double)totalHits / (totalHits + totalMisses) * 100 : 0;
        double overallAvgTime = (l1AvgTime + l2AvgTime + l3AvgTime) / 3;
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== Multi-Level Cache Statistics ===\n");
        sb.append("L1 (Memory): ").append(getL1Stats()).append("\n");
        sb.append("L2 (SSD):    ").append(getL2Stats()).append("\n");
        sb.append("L3 (DB):     ").append(getL3Stats()).append("\n");
        sb.append(String.format("Overall: Hit Rate: %.1f%%, Avg Time: %.2f ms\n", 
            overallHitRate, overallAvgTime));
        sb.append(String.format("L1 Size: %d/10000, L2 Size: %d/100000\n",
            l1Cache.size(), l2Cache.size()));
        
        return sb.toString();
    }
}
