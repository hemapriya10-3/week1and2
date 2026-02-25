package problem7;

import java.util.*;

/**
 * Problem 7: Autocomplete System for Search Engine
 * 
 * Implements search query autocomplete using Trie + HashMap hybrid approach
 * to suggest top queries based on frequency.
 */
public class AutocompleteEngine {
    private final HashMap<String, Integer> queryFrequency;  // Global query frequency
    private final TrieNode root;
    private final int maxSuggestions;
    
    /**
     * Trie node for prefix matching
     */
    private static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        List<QueryFreq> topQueries = new ArrayList<>();
        boolean isEndOfWord = false;
    }
    
    /**
     * Query frequency pair
     */
    private static class QueryFreq implements Comparable<QueryFreq> {
        String query;
        int frequency;
        
        QueryFreq(String query, int frequency) {
            this.query = query;
            this.frequency = frequency;
        }
        
        @Override
        public int compareTo(QueryFreq other) {
            return Integer.compare(other.frequency, this.frequency);  // Descending
        }
        
        @Override
        public String toString() {
            return query + " (" + frequency + ")";
        }
    }
    
    public AutocompleteEngine(int maxSuggestions) {
        this.queryFrequency = new HashMap<>();
        this.root = new TrieNode();
        this.maxSuggestions = maxSuggestions;
    }
    
    /**
     * Add/update a search query
     */
    public void addQuery(String query) {
        String normalized = query.toLowerCase().trim();
        if (normalized.isEmpty()) return;
        
        // Update frequency
        queryFrequency.put(normalized, queryFrequency.getOrDefault(normalized, 0) + 1);
        
        // Insert into Trie
        insertIntoTrie(normalized);
    }
    
    /**
     * Insert query into Trie with frequency tracking
     */
    private void insertIntoTrie(String query) {
        TrieNode node = root;
        
        for (char c : query.toCharArray()) {
            node = node.children.computeIfAbsent(c, k -> new TrieNode());
        }
        node.isEndOfWord = true;
        
        // Update top queries at each node
        int frequency = queryFrequency.get(query);
        updateTopQueries(root, new QueryFreq(query, frequency));
    }
    
    /**
     * Recursively update top queries for all prefixes
     */
    private void updateTopQueries(TrieNode node, QueryFreq queryFreq) {
        // Add query to top list
        node.topQueries.add(queryFreq);
        // Sort and keep only top K
        node.topQueries.sort(Comparator.reverseOrder());
        if (node.topQueries.size() > maxSuggestions) {
            node.topQueries = new ArrayList<>(node.topQueries.subList(0, maxSuggestions));
        }
    }
    
    /**
     * Search for autocomplete suggestions
     * Returns top K queries matching the prefix
     */
    public List<String> search(String prefix) {
        String normalized = prefix.toLowerCase().trim();
        TrieNode node = root;
        
        // Navigate to prefix node
        for (char c : normalized.toCharArray()) {
            node = node.children.get(c);
            if (node == null) {
                return new ArrayList<>();  // No matches
            }
        }
        
        // Collect results with frequencies
        List<String> results = new ArrayList<>();
        for (QueryFreq qf : node.topQueries) {
            results.add(qf.query);
        }
        
        return results;
    }
    
    /**
     * Get frequency of a query
     */
    public int getFrequency(String query) {
        return queryFrequency.getOrDefault(query.toLowerCase(), 0);
    }
    
    /**
     * Get top queries globally
     */
    public List<String> getTopQueries(int limit) {
        return queryFrequency.entrySet().stream()
            .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
            .limit(limit)
            .map(Map.Entry::getKey)
            .toList();
    }
    
    /**
     * Get all queries sorted by frequency
     */
    public Map<String, Integer> getAllQueries() {
        Map<String, Integer> result = new HashMap<>();
        queryFrequency.forEach((query, freq) -> result.put(query, freq));
        return result;
    }
}
