package problem9;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Problem 9: Two-Sum Problem Variants for Financial Transactions
 * 
 * Detects fraudulent transaction pairs, duplicates, and money laundering patterns
 * using hash table-based approaches for O(n) complexity.
 */
public class FraudDetector {
    
    /**
     * Transaction class
     */
    public static class Transaction {
        public int id;
        public double amount;
        public String merchant;
        public LocalDateTime timestamp;
        
        public Transaction(int id, double amount, String merchant, LocalDateTime timestamp) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.timestamp = timestamp;
        }
        
        @Override
        public String toString() {
            return String.format("Tx{id:%d, amt:%.2f, merchant:%s, time:%s}", 
                id, amount, merchant, timestamp);
        }
    }
    
    /**
     * Two-Sum pair result
     */
    public static class TwoSumResult {
        public int transactionId1;
        public int transactionId2;
        public double sum;
        
        public TwoSumResult(int id1, int id2, double sum) {
            this.transactionId1 = id1;
            this.transactionId2 = id2;
            this.sum = sum;
        }
        
        @Override
        public String toString() {
            return String.format("(id:%d, id:%d) sum:%.2f", transactionId1, transactionId2, sum);
        }
    }
    
    private final List<Transaction> transactions;
    
    public FraudDetector() {
        this.transactions = new ArrayList<>();
    }
    
    /**
     * Add transaction to the database
     */
    public void addTransaction(Transaction tx) {
        transactions.add(tx);
    }
    
    /**
     * Find all pairs of transactions that sum to target amount - O(n) time
     */
    public List<TwoSumResult> findTwoSum(double target) {
        List<TwoSumResult> results = new ArrayList<>();
        HashMap<Double, Integer> seen = new HashMap<>();
        
        for (Transaction tx : transactions) {
            double complement = target - tx.amount;
            
            if (seen.containsKey(complement)) {
                int prevId = seen.get(complement);
                results.add(new TwoSumResult(prevId, tx.id, target));
            }
            
            seen.put(tx.amount, tx.id);
        }
        
        return results;
    }
    
    /**
     * Find suspicious transaction pairs within time window
     */
    public List<TwoSumResult> findTwoSumWithinTimeWindow(double target, int seconds) {
        List<TwoSumResult> results = new ArrayList<>();
        
        for (int i = 0; i < transactions.size(); i++) {
            Transaction tx1 = transactions.get(i);
            
            for (int j = i + 1; j < transactions.size(); j++) {
                Transaction tx2 = transactions.get(j);
                
                // Check if within time window
                long diffSeconds = java.time.Duration.between(tx1.timestamp, tx2.timestamp)
                    .getSeconds();
                
                if (Math.abs(diffSeconds) <= seconds && 
                    Math.abs(tx1.amount + tx2.amount - target) < 0.01) {
                    results.add(new TwoSumResult(tx1.id, tx2.id, tx1.amount + tx2.amount));
                }
            }
        }
        
        return results;
    }
    
    /**
     * Detect duplicate transactions (same amount, same merchant)
     */
    public List<List<Transaction>> detectDuplicates() {
        HashMap<String, List<Transaction>> duplicates = new HashMap<>();
        
        for (Transaction tx : transactions) {
            String key = tx.amount + "_" + tx.merchant;
            duplicates.computeIfAbsent(key, k -> new ArrayList<>()).add(tx);
        }
        
        List<List<Transaction>> suspiciousDuplicates = new ArrayList<>();
        for (List<Transaction> group : duplicates.values()) {
            if (group.size() > 1) {
                suspiciousDuplicates.add(group);
            }
        }
        
        return suspiciousDuplicates;
    }
    
    /**
     * K-Sum: Find K transactions that sum to target
     */
    public List<List<Integer>> findKSum(int k, double target) {
        List<List<Integer>> results = new ArrayList<>();
        
        if (k == 2) {
            // Base case: Two-sum
            for (TwoSumResult pair : findTwoSum(target)) {
                List<Integer> list = new ArrayList<>();
                list.add(pair.transactionId1);
                list.add(pair.transactionId2);
                results.add(list);
            }
        } else {
            // Recursive case
            for (int i = 0; i < transactions.size() - k + 1; i++) {
                Transaction current = transactions.get(i);
                double remaining = target - current.amount;
                
                // Create a sublist for recursion
                List<Transaction> sublist = new ArrayList<>();
                for (int j = i + 1; j < transactions.size(); j++) {
                    sublist.add(transactions.get(j));
                }
                
                // Find (k-1)-sum in sublist
                List<List<Integer>> subResults = findKSumHelper(k - 1, remaining, sublist);
                
                for (List<Integer> subResult : subResults) {
                    List<Integer> result = new ArrayList<>();
                    result.add(current.id);
                    result.addAll(subResult);
                    results.add(result);
                }
            }
        }
        
        return results;
    }
    
    /**
     * Helper method for K-sum recursion
     */
    private List<List<Integer>> findKSumHelper(int k, double target, List<Transaction> txList) {
        List<List<Integer>> results = new ArrayList<>();
        
        if (k == 1) {
            for (Transaction tx : txList) {
                if (Math.abs(tx.amount - target) < 0.01) {
                    List<Integer> list = new ArrayList<>();
                    list.add(tx.id);
                    results.add(list);
                }
            }
        } else if (k == 2) {
            HashMap<Double, Integer> seen = new HashMap<>();
            for (Transaction tx : txList) {
                double complement = target - tx.amount;
                
                if (seen.containsKey(complement)) {
                    List<Integer> list = new ArrayList<>();
                    list.add(seen.get(complement));
                    list.add(tx.id);
                    results.add(list);
                }
                
                seen.put(tx.amount, tx.id);
            }
        } else {
            for (int i = 0; i < txList.size() - k + 1; i++) {
                Transaction current = txList.get(i);
                double remaining = target - current.amount;
                
                List<Transaction> sublist = new ArrayList<>(txList.subList(i + 1, txList.size()));
                List<List<Integer>> subResults = findKSumHelper(k - 1, remaining, sublist);
                
                for (List<Integer> subResult : subResults) {
                    List<Integer> result = new ArrayList<>();
                    result.add(current.id);
                    result.addAll(subResult);
                    results.add(result);
                }
            }
        }
        
        return results;
    }
    
    /**
     * Get transaction by ID
     */
    public Transaction getTransaction(int id) {
        return transactions.stream()
            .filter(tx -> tx.id == id)
            .findFirst()
            .orElse(null);
    }
    
    /**
     * Get all transactions
     */
    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }
}
