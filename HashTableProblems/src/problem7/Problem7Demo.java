package problem7;

/**
 * Demo for Problem 7: Autocomplete System for Search Engine
 */
public class Problem7Demo {
    public static void main(String[] args) {
        System.out.println("=== Problem 7: Autocomplete System ===\n");
        
        AutocompleteEngine engine = new AutocompleteEngine(10);
        
        // Test 1: Add search queries
        System.out.println("Test 1: Indexing Popular Search Queries");
        String[] queries = {
            "java tutorial",
            "java programming",
            "javascript",
            "java download",
            "java 21 features",
            "javascript tutorial",
            "javascript download",
            "python tutorial",
            "python programming",
            "python download",
            "java spring boot",
            "java collections",
            "javascript react",
            "java lambda",
            "javascript promise"
        };
        
        // Add queries with varying frequencies
        for (String query : queries) {
            engine.addQuery(query);
        }
        
        // Add some more to simulate popularity
        for (int i = 0; i < 5; i++) {
            engine.addQuery("java tutorial");
        }
        for (int i = 0; i < 3; i++) {
            engine.addQuery("javascript");
        }
        
        System.out.println("Indexed " + queries.length + " unique search terms\n");
        
        // Test 2: Autocomplete for "java"
        System.out.println("Test 2: Search Autocomplete - Prefix 'jav'");
        engine.addQuery("jav");
        System.out.println("Suggestions for 'jav':");
        engine.search("jav").forEach(s -> 
            System.out.println("  - " + s + " (frequency: " + engine.getFrequency(s) + ")"));
        
        // Test 3: Autocomplete for "java"
        System.out.println("\nTest 3: Search Autocomplete - Prefix 'java'");
        engine.search("java").forEach(s -> 
            System.out.println("  - " + s + " (frequency: " + engine.getFrequency(s) + ")"));
        
        // Test 4: Autocomplete for "java "
        System.out.println("\nTest 4: Search Autocomplete - Prefix 'java '");
        engine.search("java ").forEach(s -> 
            System.out.println("  - " + s));
        
        // Test 5: Autocomplete for "javascript"
        System.out.println("\nTest 5: Search Autocomplete - Prefix 'javascript'");
        engine.search("javascript").forEach(s -> 
            System.out.println("  - " + s + " (frequency: " + engine.getFrequency(s) + ")"));
        
        // Test 6: Autocomplete for "python"
        System.out.println("\nTest 6: Search Autocomplete - Prefix 'python'");
        engine.search("python").forEach(s -> 
            System.out.println("  - " + s));
        
        // Test 7: No matches
        System.out.println("\nTest 7: Non-existent Prefix");
        System.out.println("Suggestions for 'golang': " + engine.search("golang"));
        
        // Test 8: Top global queries
        System.out.println("\nTest 8: Top 5 Most Searched Queries");
        engine.getTopQueries(5).forEach((q, idx) -> {
            int freq = engine.getFrequency(q);
            String stars = "★".repeat(Math.min(freq, 5));
            System.out.println("  " + q + " " + stars + " (" + freq + ")");
        });
        
        // Test 9: Frequency updates
        System.out.println("\nTest 9: Frequency Tracking");
        System.out.println("'java tutorial' frequency: " + engine.getFrequency("java tutorial"));
        System.out.println("Adding 'java tutorial' 10 times...");
        for (int i = 0; i < 10; i++) {
            engine.addQuery("java tutorial");
        }
        System.out.println("'java tutorial' frequency: " + engine.getFrequency("java tutorial"));
        
        // Test 10: Performance test
        System.out.println("\nTest 10: Performance Test");
        AutocompleteEngine engine2 = new AutocompleteEngine(10);
        
        // Add many queries
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 100000; i++) {
            String prefix = String.valueOf((char)('a' + (i % 26)));
            engine2.addQuery(prefix + " search " + i);
        }
        long indexTime = System.currentTimeMillis() - startTime;
        
        System.out.println("Indexed 100,000 queries in " + indexTime + " ms");
        
        // Test searches
        startTime = System.currentTimeMillis();
        for (int i = 0; i < 10000; i++) {
            String prefix = String.valueOf((char)('a' + (i % 26)));
            engine2.search(prefix);
        }
        long searchTime = System.currentTimeMillis() - startTime;
        
        System.out.println("Performed 10,000 searches in " + searchTime + " ms");
        System.out.println("Average search time: " + (searchTime / 10000.0) + " ms");
    }
}
