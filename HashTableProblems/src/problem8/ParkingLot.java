package problem8;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Problem 8: Parking Lot Management with Open Addressing
 * 
 * Uses open addressing (linear probing) to manage parking lot spots.
 * Assigns spots based on license plate hash with collision handling.
 */
public class ParkingLot {
    
    enum SpotStatus {
        EMPTY, OCCUPIED, DELETED
    }
    
    /**
     * Parking space entry
     */
    public static class ParkingSpot {
        public int spotNumber;
        public SpotStatus status;
        public String licensePlate;
        public LocalDateTime entryTime;
        public LocalDateTime exitTime;
        
        public ParkingSpot() {
            this.status = SpotStatus.EMPTY;
        }
        
        @Override
        public String toString() {
            if (status == SpotStatus.EMPTY) {
                return "Spot " + spotNumber + ": EMPTY";
            }
            return String.format("Spot %d: %s (%s, since %s)",
                spotNumber, licensePlate, "OCCUPIED", entryTime);
        }
    }
    
    private final ParkingSpot[] parkingSpots;
    private final int totalSpots;
    private int occupiedCount = 0;
    private long totalProbes = 0;
    private long totalParking = 0;
    private final Random random = new Random();
    
    public ParkingLot(int totalSpots) {
        this.parkingSpots = new ParkingSpot[totalSpots];
        this.totalSpots = totalSpots;
        
        // Initialize all spots
        for (int i = 0; i < totalSpots; i++) {
            parkingSpots[i] = new ParkingSpot();
            parkingSpots[i].spotNumber = i + 1;
        }
    }
    
    /**
     * Hash function: converts license plate to spot number
     */
    private int hashFunction(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % totalSpots;
    }
    
    /**
     * Park a vehicle - returns spot number or -1 if full
     */
    public synchronized int parkVehicle(String licensePlate) {
        if (occupiedCount == totalSpots) {
            return -1;  // Lot full
        }
        
        int preferredSpot = hashFunction(licensePlate);
        int probes = 0;
        
        // Linear probing - find available spot
        for (int i = 0; i < totalSpots; i++) {
            int spotIndex = (preferredSpot + i) % totalSpots;
            
            if (parkingSpots[spotIndex].status == SpotStatus.EMPTY ||
                parkingSpots[spotIndex].status == SpotStatus.DELETED) {
                
                // Park the vehicle
                parkingSpots[spotIndex].licensePlate = licensePlate;
                parkingSpots[spotIndex].status = SpotStatus.OCCUPIED;
                parkingSpots[spotIndex].entryTime = LocalDateTime.now();
                parkingSpots[spotIndex].exitTime = null;
                
                occupiedCount++;
                totalProbes += probes;
                totalParking++;
                
                return spotIndex + 1;  // Return 1-indexed spot number
            }
            
            probes++;
        }
        
        return -1;  // Should not reach here
    }
    
    /**
     * Exit vehicle - frees up spot and calculates fee
     */
    public synchronized String exitVehicle(String licensePlate) {
        // Find the vehicle
        for (ParkingSpot spot : parkingSpots) {
            if (spot.status == SpotStatus.OCCUPIED && 
                spot.licensePlate.equals(licensePlate)) {
                
                spot.exitTime = LocalDateTime.now();
                long durationMs = java.time.Duration.between(spot.entryTime, spot.exitTime)
                    .toMillis();
                double hours = durationMs / 3600000.0;
                double fee = Math.ceil(hours) * 5.0;  // $5 per hour
                
                String result = String.format("Spot #%d freed, Duration: %.2f hours, Fee: $%.2f",
                    spot.spotNumber, hours, fee);
                
                spot.status = SpotStatus.DELETED;
                occupiedCount--;
                
                return result;
            }
        }
        
        return "Vehicle not found";
    }
    
    /**
     * Get availability status
     */
    public synchronized int getAvailableSpots() {
        return totalSpots - occupiedCount;
    }
    
    /**
     * Get occupancy percentage
     */
    public synchronized double getOccupancyPercentage() {
        return (double) occupiedCount / totalSpots * 100;
    }
    
    /**
     * Get average probes (collision metric)
     */
    public synchronized double getAverageProbes() {
        if (totalParking == 0) return 0;
        return (double) totalProbes / totalParking;
    }
    
    /**
     * Get load factor
     */
    public synchronized double getLoadFactor() {
        return (double) occupiedCount / totalSpots;
    }
    
    /**
     * Find nearest available spot
     */
    public synchronized int findNearestAvailableSpot(int preferredSpot) {
        for (int i = 0; i < totalSpots; i++) {
            int spotIndex = (preferredSpot + i) % totalSpots;
            if (parkingSpots[spotIndex].status == SpotStatus.EMPTY) {
                return spotIndex + 1;
            }
        }
        return -1;
    }
    
    /**
     * Get all statistics
     */
    public synchronized String getStatistics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Parking Lot Statistics ===\n");
        sb.append(String.format("Total Spots: %d\n", totalSpots));
        sb.append(String.format("Occupied: %d\n", occupiedCount));
        sb.append(String.format("Available: %d\n", getAvailableSpots()));
        sb.append(String.format("Occupancy: %.1f%%\n", getOccupancyPercentage()));
        sb.append(String.format("Load Factor: %.2f\n", getLoadFactor()));
        sb.append(String.format("Avg Probes: %.2f\n", getAverageProbes()));
        sb.append(String.format("Total Vehicles Parked: %d\n", totalParking));
        
        return sb.toString();
    }
    
    /**
     * Display spot status
     */
    public synchronized void displaySpots(int limit) {
        System.out.println("=== Parking Lot Layout ===");
        for (int i = 0; i < Math.min(limit, totalSpots); i++) {
            ParkingSpot spot = parkingSpots[i];
            if (spot.status == SpotStatus.OCCUPIED) {
                System.out.printf("Spot %3d: [OCCUPIED] %s\n", spot.spotNumber, spot.licensePlate);
            } else {
                System.out.printf("Spot %3d: [EMPTY]\n", spot.spotNumber);
            }
        }
        if (limit < totalSpots) {
            System.out.println("... (" + (totalSpots - limit) + " more spots)");
        }
    }
    
    /**
     * Get vehicle location
     */
    public synchronized int findVehicle(String licensePlate) {
        for (ParkingSpot spot : parkingSpots) {
            if (spot.status == SpotStatus.OCCUPIED && 
                spot.licensePlate.equals(licensePlate)) {
                return spot.spotNumber;
            }
        }
        return -1;
    }
}
