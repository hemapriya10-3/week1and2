package problem5;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Problem 5: Real-Time Analytics Dashboard for Website Traffic
 * 
 * Processes page view events in real-time, maintains analytics on
 * top pages, unique visitors, and traffic sources.
 */
public class AnalyticsDashboard {
    private final ConcurrentHashMap<String, AtomicInteger> pageViewCounts;    // URL → visit count
    private final ConcurrentHashMap<String, Set<String>> uniqueVisitors;      // URL → visitor IDs
    private final ConcurrentHashMap<String, AtomicInteger> trafficSources;    // source → count
    private final List<PageViewEvent> eventLog;
    private volatile long lastUpdateTime;
    
    public AnalyticsDashboard() {
        this.pageViewCounts = new ConcurrentHashMap<>();
        this.uniqueVisitors = new ConcurrentHashMap<>();
        this.trafficSources = new ConcurrentHashMap<>();
        this.eventLog = new CopyOnWriteArrayList<>();
        this.lastUpdateTime = System.currentTimeMillis();
    }
    
    /**
     * Page view event
     */
    public static class PageViewEvent {
        public String url;
        public String userId;
        public String source;
        public long timestamp;
        
        public PageViewEvent(String url, String userId, String source) {
            this.url = url;
            this.userId = userId;
            this.source = source;
            this.timestamp = System.currentTimeMillis();
        }
        
        @Override
        public String toString() {
            return String.format("Event{url='%s', user='%s', source='%s', time=%d}",
                url, userId, source, timestamp);
        }
    }
    
    /**
     * Process incoming page view event - O(1) operation
     */
    public void processEvent(PageViewEvent event) {
        // Update page view count
        pageViewCounts.computeIfAbsent(event.url, k -> new AtomicInteger(0))
            .incrementAndGet();
        
        // Track unique visitor
        uniqueVisitors.computeIfAbsent(event.url, k -> ConcurrentHashMap.newKeySet())
            .add(event.userId);
        
        // Update traffic source count
        trafficSources.computeIfAbsent(event.source, k -> new AtomicInteger(0))
            .incrementAndGet();
        
        // Log event
        eventLog.add(event);
    }
    
    /**
     * Get top N pages
     */
    public List<PageStats> getTopPages(int limit) {
        return pageViewCounts.entrySet().stream()
            .map(entry -> {
                String url = entry.getKey();
                int views = entry.getValue().get();
                int uniqueCount = uniqueVisitors.getOrDefault(url, new HashSet<>()).size();
                return new PageStats(url, views, uniqueCount);
            })
            .sorted(Comparator.comparingInt(PageStats::getViews).reversed())
            .limit(limit)
            .toList();
    }
    
    /**
     * Get traffic source distribution
     */
    public Map<String, Double> getTrafficSourceDistribution() {
        long totalViews = trafficSources.values().stream()
            .mapToLong(v -> v.get())
            .sum();
        
        if (totalViews == 0) return new HashMap<>();
        
        return trafficSources.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> (double) e.getValue().get() / totalViews * 100
            ));
    }
    
    /**
     * Get unique visitor count for a page
     */
    public int getUniqueVisitorCount(String url) {
        return uniqueVisitors.getOrDefault(url, new HashSet<>()).size();
    }
    
    /**
     * Get page view count
     */
    public int getPageViewCount(String url) {
        AtomicInteger count = pageViewCounts.get(url);
        return count != null ? count.get() : 0;
    }
    
    /**
     * Page statistics
     */
    public static class PageStats {
        public String url;
        public int totalViews;
        public int uniqueVisitors;
        
        public PageStats(String url, int totalViews, int uniqueVisitors) {
            this.url = url;
            this.totalViews = totalViews;
            this.uniqueVisitors = uniqueVisitors;
        }
        
        public int getViews() {
            return totalViews;
        }
        
        @Override
        public String toString() {
            return String.format("%s - %d views (%d unique)", url, totalViews, uniqueVisitors);
        }
    }
    
    /**
     * Dashboard snapshot
     */
    public String getDashboardSnapshot() {
        StringBuilder sb = new StringBuilder();
        
        sb.append("=== ANALYTICS DASHBOARD ===\n");
        sb.append("Timestamp: ").append(LocalDateTime.now()).append("\n\n");
        
        sb.append("Top 10 Pages:\n");
        List<PageStats> topPages = getTopPages(10);
        int rank = 1;
        for (PageStats page : topPages) {
            sb.append(String.format("%2d. %s - %d views (%d unique)\n", 
                rank++, page.url, page.totalViews, page.uniqueVisitors));
        }
        
        sb.append("\nTraffic Sources:\n");
        getTrafficSourceDistribution().entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .forEach(entry -> sb.append(String.format("  %s: %.1f%%\n", 
                entry.getKey(), entry.getValue())));
        
        sb.append("\nTotal Page Views: ").append(getTotalPageViews()).append("\n");
        sb.append("Unique Users: ").append(getTotalUniqueUsers()).append("\n");
        
        return sb.toString();
    }
    
    /**
     * Get total page views
     */
    public long getTotalPageViews() {
        return pageViewCounts.values().stream()
            .mapToLong(v -> v.get())
            .sum();
    }
    
    /**
     * Get total unique users
     */
    public int getTotalUniqueUsers() {
        return uniqueVisitors.values().stream()
            .mapToInt(Set::size)
            .sum();
    }
}
