package problem10;

import java.util.ArrayList;
import java.util.List;

/**
 * Demo for Problem 10: Multi-Level Cache System
 */
public class Problem10Demo {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Problem 10: Multi-Level Cache System ===\n");
        
        MultiLevelCache cache = new MultiLevelCache();
        
        // Pre-load some videos
        for (int i = 1; i <= 5; i++) {
            String videoId = "video_" + i;
            cache.addVideo(videoId, new MultiLevelCache.VideoData(videoId, new byte[1024], 1));
        }
        
        // Test 1: L1 Cache Hit
        System.out.println("Test 1: L1 Cache Hit");
        long start = System.currentTimeMillis();
        MultiLevelCache.VideoData video1 = cache.getVideo("video_1");
        long time1 = System.currentTimeMillis() - start;
        System.out.println("getVideo(\"video_1\") → L1 Cache HIT (" + time1 + "ms)\n");
        
        // Test 2: L2 Cache Hit (miss from L1, hit from L2)
        System.out.println("Test 2: L2 Cache Hit after L1 Miss");
        MultiLevelCache.VideoData video2 = cache.getVideo("video_100");
        System.out.println();
        
        // Test 3: L3 Database Hit
        System.out.println("Test 3: L3 Database Hit (new video)");
        start = System.currentTimeMillis();
        MultiLevelCache.VideoData video3 = cache.getVideo("video_999");
        time1 = System.currentTimeMillis() - start;
        System.out.println("Total access time: " + time1 + "ms\n");
        
        // Test 4: Promotion from L2 to L1
        System.out.println("Test 4: Testing Promotion from L2 to L1");
        System.out.println("Accessing video_2 multiple times to trigger promotion...");
        for (int i = 0; i < 6; i++) {
            cache.getVideo("video_2");
            if (i < 5) System.out.println("Access " + (i + 1) + "/5");
        }
        System.out.println();
        
        // Test 5: Performance test
        System.out.println("Test 5: Performance Under Load");
        MultiLevelCache cache2 = new MultiLevelCache();
        
        // Pre-populate with some videos
        for (int i = 0; i < 50; i++) {
            String videoId = "video_" + i;
            cache2.addVideo(videoId, new MultiLevelCache.VideoData(videoId, new byte[1024], 1));
        }
        
        long testStart = System.currentTimeMillis();
        for (int i = 0; i < 1000; i++) {
            String videoId = "video_" + (i % 100);  // Mix of hits and misses
            cache2.getVideo(videoId);
        }
        long testEnd = System.currentTimeMillis();
        
        System.out.println("Completed 1000 access operations in " + (testEnd - testStart) + " ms");
        System.out.println("Average access time: " + ((testEnd - testStart) / 1000.0) + " ms");
        System.out.println();
        
        // Test 6: Cache statistics
        System.out.println("Test 6: Cache Statistics");
        System.out.println(cache2.getOverallStatistics());
        
        // Test 7: Access pattern simulation (realistic video streaming)
        System.out.println("Test 7: Realistic Access Pattern");
        MultiLevelCache cache3 = new MultiLevelCache();
        
        // Add 100 videos
        for (int i = 0; i < 100; i++) {
            String videoId = "video_" + i;
            cache3.addVideo(videoId, new MultiLevelCache.VideoData(videoId, new byte[1024], 1));
        }
        
        System.out.println("Simulating 500 user accesses...");
        // Simulate realistic pattern: some videos are very popular, others rarely watched
        List<String> popularVideos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            popularVideos.add("video_" + i);  // Popular videos
        }
        
        testStart = System.currentTimeMillis();
        for (int i = 0; i < 500; i++) {
            String videoId;
            if (Math.random() < 0.7) {
                // 70% chance to watch popular video
                videoId = popularVideos.get((int)(Math.random() * popularVideos.size()));
            } else {
                // 30% chance to watch random video
                videoId = "video_" + (int)(Math.random() * 100);
            }
            cache3.getVideo(videoId);
        }
        testEnd = System.currentTimeMillis();
        
        System.out.println("Access pattern simulation completed in " + (testEnd - testStart) + " ms");
        System.out.println();
        System.out.println(cache3.getOverallStatistics());
        
        // Test 8: Memory efficiency
        System.out.println("Test 8: L1 Cache Capacity Management (LRU Eviction)");
        MultiLevelCache cache4 = new MultiLevelCache();
        
        System.out.println("Filling L1 cache with 10,100 videos (max: 10,000)...");
        for (int i = 1; i <= 10100; i++) {
            String videoId = "video_" + i;
            cache4.addVideo(videoId, new MultiLevelCache.VideoData(videoId, new byte[1024], 1));
        }
        
        System.out.println("Accessing early videos to check LRU eviction...");
        MultiLevelCache.VideoData checkVideo1 = cache4.getVideo("video_1");  // Should be evicted
        MultiLevelCache.VideoData checkVideo100 = cache4.getVideo("video_100");
        
        System.out.println("\n" + cache4.getOverallStatistics());
    }
}
