package problem1;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Problem 1: Social Media Username Availability Checker
 * 
 * System to check username availability in O(1) time for a social media platform
 * with 10 million users. Handles 1000 concurrent checks per second.
 */
public class UsernameChecker {
    private final ConcurrentHashMap<String, Long> usernameToUserId;  // O(1) lookup
    private final ConcurrentHashMap<String, Integer> attemptFrequency; // Track popularity
    private final Set<String> availableUsernames;
    
    public UsernameChecker() {
        this.usernameToUserId = new ConcurrentHashMap<>();
        this.attemptFrequency = new ConcurrentHashMap<>();
        this.availableUsernames = ConcurrentHashMap.newKeySet();
    }
    
    /**
     * Register a new username
     * Time Complexity: O(1)
     */
    public void registerUsername(String username, long userId) {
        usernameToUserId.put(username.toLowerCase(), userId);
        availableUsernames.remove(username.toLowerCase());
    }
    
    /**
     * Check if username is available
     * Time Complexity: O(1)
     */
    public boolean checkAvailability(String username) {
        String lowerUsername = username.toLowerCase();
        
        // Track attempt
        attemptFrequency.merge(lowerUsername, 1, Integer::sum);
        
        // O(1) lookup
        return !usernameToUserId.containsKey(lowerUsername);
    }
    
    /**
     * Get username availability status
     */
    public String getAvailabilityStatus(String username) {
        boolean available = checkAvailability(username);
        return available ? "true (available)" : "false (already taken)";
    }
    
    /**
     * Suggest similar available usernames
     */
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        String base = username.toLowerCase();
        
        // Strategy 1: Append numbers
        for (int i = 1; i <= 5; i++) {
            String candidate = base + i;
            if (!usernameToUserId.containsKey(candidate)) {
                suggestions.add(candidate);
            }
        }
        
        // Strategy 2: Replace characters
        if (base.length() > 0) {
            String candidate = base + "_";
            if (!usernameToUserId.containsKey(candidate)) {
                suggestions.add(candidate);
            }
        }
        
        // Strategy 3: Replace similar characters
        String candidate = base.replace("o", "0").replace("l", "1");
        if (!base.equals(candidate) && !usernameToUserId.containsKey(candidate)) {
            suggestions.add(candidate);
        }
        
        return suggestions;
    }
    
    /**
     * Get most attempted usernames
     */
    public List<Map.Entry<String, Integer>> getMostAttempted(int limit) {
        return attemptFrequency.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(limit)
            .toList();
    }
    
    /**
     * Get top attempted username
     */
    public String getTopAttemptedUsername() {
        return attemptFrequency.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("None");
    }
    
    /**
     * Get attempt frequency for a username
     */
    public int getAttemptFrequency(String username) {
        return attemptFrequency.getOrDefault(username.toLowerCase(), 0);
    }
    
    /**
     * Get total registered usernames
     */
    public int getTotalRegistered() {
        return usernameToUserId.size();
    }
}
