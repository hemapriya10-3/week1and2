package problem8;

import java.util.ArrayList;
import java.util.List;

/**
 * Demo for Problem 8: Parking Lot Management with Open Addressing
 */
public class Problem8Demo {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Problem 8: Parking Lot Management ===\n");
        
        ParkingLot lot = new ParkingLot(10);
        
        // Test 1: Single vehicle parking
        System.out.println("Test 1: Basic Parking Operations");
        int spot1 = lot.parkVehicle("ABC-1234");
        System.out.println("parkVehicle(\"ABC-1234\") → Assigned spot #" + spot1);
        
        int spot2 = lot.parkVehicle("ABC-1235");
        System.out.println("parkVehicle(\"ABC-1235\") → Assigned spot #" + spot2);
        
        int spot3 = lot.parkVehicle("XYZ-9999");
        System.out.println("parkVehicle(\"XYZ-9999\") → Assigned spot #" + spot3);
        
        System.out.println("\nAvailable spots: " + lot.getAvailableSpots());
        System.out.println("Occupancy: " + String.format("%.1f%%", lot.getOccupancyPercentage()));
        
        // Test 2: Display lot status
        System.out.println("\nTest 2: Parking Lot Layout");
        lot.displaySpots(10);
        
        // Test 3: Exit vehicle
        System.out.println("\nTest 3: Vehicle Exit and Fee Calculation");
        System.out.println(lot.exitVehicle("ABC-1234"));
        System.out.println("Available spots after exit: " + lot.getAvailableSpots());
        
        // Test 4: Collision handling (linear probing)
        System.out.println("\nTest 4: Hash Collision and Linear Probing");
        ParkingLot lot2 = new ParkingLot(20);
        
        // These might hash to nearby spots (simulating collisions)
        String[] licenses = {
            "A11-1111",
            "B22-2222",
            "C33-3333",
            "D44-4444",
            "E55-5555"
        };
        
        for (String license : licenses) {
            int spot = lot2.parkVehicle(license);
            System.out.println("Parked " + license + " at spot #" + spot);
        }
        
        // Test 5: Fill up lot
        System.out.println("\nTest 5: Fill Up Parking Lot");
        ParkingLot lot3 = new ParkingLot(5);
        
        List<String> parkedVehicles = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            String license = "VEH-" + String.format("%04d", i);
            int spot = lot3.parkVehicle(license);
            
            if (spot > 0) {
                parkedVehicles.add(license);
                System.out.println("Vehicle " + license + " parked at spot #" + spot);
            } else {
                System.out.println("Vehicle " + license + " → LOT FULL! Parking denied.");
            }
        }
        
        // Test 6: Find vehicle
        System.out.println("\nTest 6: Find Vehicle Location");
        String searchVehicle = parkedVehicles.get(0);
        int location = lot3.findVehicle(searchVehicle);
        System.out.println("findVehicle(\"" + searchVehicle + "\") → Spot #" + location);
        
        // Test 7: Collision statistics
        System.out.println("\nTest 7: Collision and Probing Statistics");
        ParkingLot lot4 = new ParkingLot(100);
        
        for (int i = 0; i < 50; i++) {
            String license = "CAR-" + String.format("%05d", i);
            lot4.parkVehicle(license);
        }
        
        System.out.println(lot4.getStatistics());
        
        // Test 8: Performance test - concurrent parking
        System.out.println("Test 8: High-Concurrency Parking Simulation");
        ParkingLot lot5 = new ParkingLot(1000);
        
        int numThreads = 50;
        int vehiclesPerThread = 15;
        Thread[] threads = new Thread[numThreads];
        
        long startTime = System.currentTimeMillis();
        
        for (int t = 0; t < numThreads; t++) {
            final int threadId = t;
            threads[t] = new Thread(() -> {
                for (int i = 0; i < vehiclesPerThread; i++) {
                    String license = "THR" + threadId + "-" + String.format("%03d", i);
                    lot5.parkVehicle(license);
                }
            });
            threads[t].start();
        }
        
        for (Thread t : threads) {
            t.join();
        }
        
        long endTime = System.currentTimeMillis();
        
        System.out.println("Parked " + (numThreads * vehiclesPerThread) + 
            " vehicles concurrently in " + (endTime - startTime) + " ms");
        System.out.println(lot5.getStatistics());
        
        // Test 9: Load factor analysis
        System.out.println("Test 9: Load Factor Impact Analysis");
        ParkingLot lot6 = new ParkingLot(50);
        
        System.out.println("Load Factor | Avg Probes | Status");
        System.out.println("-----------------------------------------");
        
        for (int i = 0; i < 45; i++) {
            String license = "VEH-LF-" + String.format("%02d", i);
            lot6.parkVehicle(license);
            
            if ((i + 1) % 10 == 0) {
                System.out.printf("    %.2f    |    %.2f    | %d/%d\n",
                    lot6.getLoadFactor(),
                    lot6.getAverageProbes(),
                    i + 1,
                    lot6.totalSpots);
            }
        }
    }
}
