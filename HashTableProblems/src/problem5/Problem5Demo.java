package problem5;

import java.util.*;

/**
 * Demo for Problem 5: Real-Time Analytics Dashboard
 */
public class Problem5Demo {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Problem 5: Real-Time Analytics Dashboard ===\n");
        
        AnalyticsDashboard dashboard = new AnalyticsDashboard();
        
        // Test 1: Single event processing
        System.out.println("Test 1: Processing Individual Events");
        AnalyticsDashboard.PageViewEvent event1 = new AnalyticsDashboard.PageViewEvent(
            "/article/breaking-news", "user_123", "google");
        AnalyticsDashboard.PageViewEvent event2 = new AnalyticsDashboard.PageViewEvent(
            "/article/breaking-news", "user_456", "facebook");
        
        dashboard.processEvent(event1);
        dashboard.processEvent(event2);
        
        System.out.println("Processed: " + event1);
        System.out.println("Processed: " + event2 + "\n");
        
        // Test 2: Simulate traffic
        System.out.println("Test 2: Simulating Website Traffic");
        String[] urls = {
            "/article/breaking-news",
            "/sports/championship",
            "/technology/ai-trends",
            "/lifestyle/health",
            "/business/markets"
        };
        
        String[] sources = {"google", "facebook", "twitter", "direct", "other"};
        
        // Generate sample events
        Random rand = new Random(42);
        for (int i = 0; i < 500; i++) {
            String url = urls[rand.nextInt(urls.length)];
            String source = sources[rand.nextInt(sources.length)];
            String userId = "user_" + rand.nextInt(200);
            
            AnalyticsDashboard.PageViewEvent event = 
                new AnalyticsDashboard.PageViewEvent(url, userId, source);
            dashboard.processEvent(event);
        }
        
        System.out.println("Processed 500 page view events\n");
        
        // Test 3: Display dashboard
        System.out.println("Test 3: Dashboard Summary");
        System.out.println(dashboard.getDashboardSnapshot());
        
        // Test 4: Specific page stats
        System.out.println("Test 4: Detailed Page Statistics");
        for (String url : urls) {
            System.out.println(String.format("%s → %d views, %d unique visitors",
                url, 
                dashboard.getPageViewCount(url),
                dashboard.getUniqueVisitorCount(url)));
        }
        
        // Test 5: Traffic source breakdown
        System.out.println("\nTest 5: Traffic Source Breakdown");
        dashboard.getTrafficSourceDistribution().entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .forEach(entry -> {
                String percent = String.format("%.1f", entry.getValue());
                int barLength = (int)(entry.getValue() / 2);
                String bar = "█".repeat(barLength);
                System.out.printf("%10s: %s %s%%\n", entry.getKey(), bar, percent);
            });
        
        // Test 6: Performance test - concurrent event processing
        System.out.println("\nTest 6: High Volume Event Processing");
        AnalyticsDashboard dashboard2 = new AnalyticsDashboard();
        
        int numThreads = 100;
        int eventsPerThread = 100;
        Thread[] threads = new Thread[numThreads];
        
        long startTime = System.currentTimeMillis();
        
        for (int t = 0; t < numThreads; t++) {
            final int threadId = t;
            threads[t] = new Thread(() -> {
                for (int i = 0; i < eventsPerThread; i++) {
                    String url = urls[rand.nextInt(urls.length)];
                    String source = sources[rand.nextInt(sources.length)];
                    String userId = "user_" + (threadId * 100 + i);
                    
                    AnalyticsDashboard.PageViewEvent event = 
                        new AnalyticsDashboard.PageViewEvent(url, userId, source);
                    dashboard2.processEvent(event);
                }
            });
            threads[t].start();
        }
        
        for (Thread t : threads) {
            t.join();
        }
        
        long endTime = System.currentTimeMillis();
        
        System.out.println("Processed " + (numThreads * eventsPerThread) + 
            " events from " + numThreads + " concurrent threads");
        System.out.println("Total time: " + (endTime - startTime) + " ms");
        System.out.println("Events per second: " + 
            ((numThreads * eventsPerThread * 1000) / (endTime - startTime)));
        System.out.println("Total page views: " + dashboard2.getTotalPageViews());
        System.out.println("Total unique users: " + dashboard2.getTotalUniqueUsers());
    }
}
