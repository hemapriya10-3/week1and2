package problem1;

/**
 * Demo for Problem 1: Social Media Username Availability Checker
 */
public class Problem1Demo {
    public static void main(String[] args) {
        UsernameChecker checker = new UsernameChecker();
        
        // Register some usernames
        checker.registerUsername("john_doe", 1001L);
        checker.registerUsername("jane_smith", 1002L);
        checker.registerUsername("admin", 1003L);
        
        System.out.println("=== Problem 1: Social Media Username Availability Checker ===\n");
        
        // Test availability checks
        System.out.println("Availability Checks:");
        System.out.println("checkAvailability(\"john_doe\") → " + 
            checker.getAvailabilityStatus("john_doe"));
        System.out.println("checkAvailability(\"jane_smith\") → " + 
            checker.getAvailabilityStatus("jane_smith"));
        System.out.println("checkAvailability(\"new_user\") → " + 
            checker.getAvailabilityStatus("new_user"));
        
        // Simulate multiple attempts on the same username
        System.out.println("\nSimulating attempt frequency tracking:");
        for (int i = 0; i < 100; i++) {
            checker.checkAvailability("admin");
        }
        for (int i = 0; i < 50; i++) {
            checker.checkAvailability("new_user");
        }
        for (int i = 0; i < 75; i++) {
            checker.checkAvailability("premium");
        }
        
        System.out.println("Attempt Frequency for 'admin': " + 
            checker.getAttemptFrequency("admin"));
        System.out.println("Attempt Frequency for 'new_user': " + 
            checker.getAttemptFrequency("new_user"));
        System.out.println("Attempt Frequency for 'premium': " + 
            checker.getAttemptFrequency("premium"));
        
        System.out.println("\nMost Attempted Usernames (Top 3):");
        checker.getMostAttempted(3).forEach(entry -> 
            System.out.println("  " + entry.getKey() + " → " + entry.getValue() + " attempts"));
        
        System.out.println("\nTop Attempted Username: " + 
            checker.getTopAttemptedUsername());
        
        // Test suggestions
        System.out.println("\nAlternative Username Suggestions:");
        System.out.println("Suggestions for 'john_doe':");
        checker.suggestAlternatives("john_doe").forEach(s -> 
            System.out.println("  - " + s));
        
        System.out.println("\nSuggestions for 'admin':");
        checker.suggestAlternatives("admin").forEach(s -> 
            System.out.println("  - " + s));
        
        // Test concurrent access simulation
        System.out.println("\nSimulating concurrent requests (1000 checks):");
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 1000; i++) {
            checker.checkAvailability("username" + (i % 100));
        }
        long endTime = System.currentTimeMillis();
        System.out.println("Processed 1000 concurrent checks in " + 
            (endTime - startTime) + " ms");
        System.out.println("Total registered users: " + checker.getTotalRegistered());
    }
}
