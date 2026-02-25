package problem9;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Demo for Problem 9: Two-Sum Problem Variants for Financial Transactions
 */
public class Problem9Demo {
    public static void main(String[] args) {
        System.out.println("=== Problem 9: Fraud Detection - Two-Sum Variants ===\n");
        
        FraudDetector detector = new FraudDetector();
        
        // Create sample transactions
        LocalDateTime baseTime = LocalDateTime.now();
        
        FraudDetector.Transaction tx1 = 
            new FraudDetector.Transaction(1, 500.00, "Store A", baseTime.plusMinutes(0));
        FraudDetector.Transaction tx2 = 
            new FraudDetector.Transaction(2, 300.00, "Store B", baseTime.plusMinutes(5));
        FraudDetector.Transaction tx3 = 
            new FraudDetector.Transaction(3, 200.00, "Store C", baseTime.plusMinutes(10));
        FraudDetector.Transaction tx4 = 
            new FraudDetector.Transaction(4, 150.00, "Store D", baseTime.plusMinutes(15));
        FraudDetector.Transaction tx5 = 
            new FraudDetector.Transaction(5, 300.00, "Store A", baseTime.plusMinutes(20));
        FraudDetector.Transaction tx6 = 
            new FraudDetector.Transaction(6, 300.00, "Store B", baseTime.plusMinutes(25));
        
        detector.addTransaction(tx1);
        detector.addTransaction(tx2);
        detector.addTransaction(tx3);
        detector.addTransaction(tx4);
        detector.addTransaction(tx5);
        detector.addTransaction(tx6);
        
        System.out.println("Test Transactions:");
        detector.getAllTransactions().forEach(tx -> System.out.println("  " + tx));
        
        // Test 1: Find Two-Sum (money laundering detection)
        System.out.println("\nTest 1: Two-Sum Detection (target: 500)");
        System.out.println("Finding pairs that sum to 500:");
        List<FraudDetector.TwoSumResult> twoSumResults = detector.findTwoSum(500);
        if (twoSumResults.isEmpty()) {
            System.out.println("  No suspicious pairs found");
        } else {
            twoSumResults.forEach(result -> {
                FraudDetector.Transaction t1 = detector.getTransaction(result.transactionId1);
                FraudDetector.Transaction t2 = detector.getTransaction(result.transactionId2);
                System.out.printf("  [SUSPICIOUS] Tx#%d (%.2f) + Tx#%d (%.2f) = %.2f\n",
                    t1.id, t1.amount, t2.id, t2.amount, result.sum);
            });
        }
        
        // Test 2: Find Two-Sum different target
        System.out.println("\nTest 2: Two-Sum Detection (target: 650)");
        List<FraudDetector.TwoSumResult> twoSumResults2 = detector.findTwoSum(650);
        if (twoSumResults2.isEmpty()) {
            System.out.println("  No suspicious pairs found");
        } else {
            twoSumResults2.forEach(result -> {
                FraudDetector.Transaction t1 = detector.getTransaction(result.transactionId1);
                FraudDetector.Transaction t2 = detector.getTransaction(result.transactionId2);
                System.out.printf("  [SUSPICIOUS] Tx#%d (%.2f) + Tx#%d (%.2f) = %.2f\n",
                    t1.id, t1.amount, t2.id, t2.amount, result.sum);
            });
        }
        
        // Test 3: Time-window based detection
        System.out.println("\nTest 3: Two-Sum Within Time Window (30 seconds, target: 500)");
        List<FraudDetector.TwoSumResult> timeWindowResults = 
            detector.findTwoSumWithinTimeWindow(500, 30);
        if (timeWindowResults.isEmpty()) {
            System.out.println("  No suspicious pairs within time window");
        } else {
            timeWindowResults.forEach(result -> {
                FraudDetector.Transaction t1 = detector.getTransaction(result.transactionId1);
                FraudDetector.Transaction t2 = detector.getTransaction(result.transactionId2);
                System.out.printf("  [TIME-SUSPICIOUS] Tx#%d (%.2f) + Tx#%d (%.2f) = %.2f\n",
                    t1.id, t1.amount, t2.id, t2.amount, result.sum);
            });
        }
        
        // Test 4: Duplicate detection
        System.out.println("\nTest 4: Duplicate Transaction Detection");
        List<List<FraudDetector.Transaction>> duplicates = detector.detectDuplicates();
        
        if (duplicates.isEmpty()) {
            System.out.println("  No duplicates found");
        } else {
            for (List<FraudDetector.Transaction> group : duplicates) {
                System.out.println("  [DUPLICATE GROUP] Amount: " + group.get(0).amount + 
                    ", Merchant: " + group.get(0).merchant);
                for (FraudDetector.Transaction tx : group) {
                    System.out.println("    - Tx#" + tx.id + " at " + tx.timestamp);
                }
            }
        }
        
        // Test 5: K-Sum (3-sum)
        System.out.println("\nTest 5: K-Sum Detection (k=3, target: 1000)");
        List<List<Integer>> kSumResults = detector.findKSum(3, 1000);
        if (kSumResults.isEmpty()) {
            System.out.println("  No triplets found that sum to 1000");
        } else {
            for (List<Integer> triplet : kSumResults) {
                double sum = 0;
                System.out.print("  [TRIPLET MATCH] ");
                for (Integer id : triplet) {
                    FraudDetector.Transaction tx = detector.getTransaction(id);
                    System.out.print("Tx#" + tx.id + "(" + tx.amount + ") + ");
                    sum += tx.amount;
                }
                System.out.println("= " + sum);
            }
        }
        
        // Test 6: K-Sum (4-sum)
        System.out.println("\nTest 6: K-Sum Detection (k=4, target: 1050)");
        List<List<Integer>> kSumResults4 = detector.findKSum(4, 1050);
        if (kSumResults4.isEmpty()) {
            System.out.println("  No quadruplets found that sum to 1050");
        } else {
            System.out.println("  Found: " + kSumResults4.size() + " quadruplet(s)");
            for (List<Integer> quad : kSumResults4) {
                System.out.print("  Transactions: ");
                double sum = 0;
                for (Integer id : quad) {
                    FraudDetector.Transaction tx = detector.getTransaction(id);
                    System.out.print(tx.id + " ");
                    sum += tx.amount;
                }
                System.out.println("(sum: " + sum + ")");
            }
        }
        
        // Test 7: Performance
        System.out.println("\nTest 7: Performance Test with Many Transactions");
        FraudDetector detector2 = new FraudDetector();
        
        LocalDateTime baseTime2 = LocalDateTime.now();
        for (int i = 0; i < 1000; i++) {
            double amount = Math.random() * 1000;
            String merchant = "Merchant_" + (i % 50);
            FraudDetector.Transaction tx = new FraudDetector.Transaction(i, amount, merchant, 
                baseTime2.plusSeconds(i));
            detector2.addTransaction(tx);
        }
        
        long startTime = System.currentTimeMillis();
        List<FraudDetector.TwoSumResult> performanceResults = detector2.findTwoSum(500);
        long endTime = System.currentTimeMillis();
        
        System.out.println("Processed 1000 transactions");
        System.out.println("Two-sum queries completed in " + (endTime - startTime) + " ms");
        System.out.println("Found " + performanceResults.size() + " suspicious pairs");
    }
}
