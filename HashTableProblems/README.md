# Hash Table Problems - Complete Solution Suite

## Overview
This project contains comprehensive implementations of 10 advanced hash table problems, covering real-world scenarios from social media platforms to financial systems.

## Project Structure

```
HashTableProblems/
├── src/
│   ├── problem1/   → Social Media Username Availability Checker
│   ├── problem2/   → E-commerce Flash Sale Inventory Manager
│   ├── problem3/   → DNS Cache with TTL
│   ├── problem4/   → Plagiarism Detection System
│   ├── problem5/   → Real-Time Analytics Dashboard
│   ├── problem6/   → Distributed Rate Limiter
│   ├── problem7/   → Autocomplete System
│   ├── problem8/   → Parking Lot Management
│   ├── problem9/   → Two-Sum Problem Variants (Fraud Detection)
│   ├── problem10/  → Multi-Level Cache System
│   └── AllProblemsRunner.java → Main entry point
```

## Problems Overview

### Problem 1: Social Media Username Availability Checker
**Concepts**: Hash table basics, O(1) lookup, frequency counting  
**Features**:
- O(1) username availability check
- Suggestion engine for alternative usernames
- Track popularity of attempted usernames
- Handle 1000 concurrent checks/second

**Key Classes**:
- `UsernameChecker`: Main checker using ConcurrentHashMap
- `Problem1Demo`: Usage examples

### Problem 2: E-commerce Flash Sale Inventory Manager
**Concepts**: Concurrent access, collision resolution, atomic operations  
**Features**:
- Real-time stock tracking
- Concurrent purchase handling
- FIFO waiting list for out-of-stock items
- Thread-safe operations

**Key Classes**:
- `InventoryManager`: Manages product stock
- `TokenBucket` simulator for rate limiting

### Problem 3: DNS Cache with TTL
**Concepts**: TTL expiration, background cleanup, LRU eviction  
**Features**:
- Domain → IP mapping with expiration
- Automatic cleanup of expired entries
- Cache hit/miss statistics
- LRU eviction policy

**Key Classes**:
- `DNSCache`: Multi-threaded DNS cache
- `DNSEntry`: Cache entry with TTL

### Problem 4: Plagiarism Detection System
**Concepts**: String hashing, n-gram analysis, frequency counting  
**Features**:
- Extract n-grams from documents
- Similarity calculation
- Plagiarism detection (>70% similarity)
- Performance: O(n) document analysis

**Key Classes**:
- `PlagiarismDetector`: N-gram based detector
- `AnalysisResult`: Detailed plagiarism report

### Problem 5: Real-Time Analytics Dashboard
**Concepts**: Frequency counting, multiple hash tables, concurrent updates  
**Features**:
- Real-time page view tracking
- Top pages ranking
- Unique visitor counting
- Traffic source distribution
- Handle 1M+ page views/hour

**Key Classes**:
- `AnalyticsDashboard`: Event processor
- `PageViewEvent`: Event model
- `PageStats`: Statistics aggregation

### Problem 6: Distributed Rate Limiter
**Concepts**: Token bucket algorithm, time-based refill, O(1) checks  
**Features**:
- Token bucket rate limiting
- Per-client request throttling
- 1000 requests/hour limit (configurable)
- Sub-millisecond lookup time
- Support for custom rates

**Key Classes**:
- `RateLimiter`: Main rate limiter
- `TokenBucket`: Token bucket implementation

### Problem 7: Autocomplete System
**Concepts**: Trie + HashMap hybrid, frequency tracking, prefix matching  
**Features**:
- Trie-based prefix matching
- Top K suggestions per prefix
- Frequency tracking
- Support for 10M+ queries
- <50ms response time

**Key Classes**:
- `AutocompleteEngine`: Trie-based autocomplete
- `TrieNode`: Trie node with top queries

### Problem 8: Parking Lot Management
**Concepts**: Open addressing, linear probing, hash collisions  
**Features**:
- Open addressing with linear probing
- License plate hashing
- Entry/exit billing
- Occupancy tracking
- Collision metrics (probes, load factor)

**Key Classes**:
- `ParkingLot`: Lot manager
- `ParkingSpot`: Individual spot representation

### Problem 9: Two-Sum Problem Variants
**Concepts**: Two-sum, K-sum, time windows, duplicate detection  
**Features**:
- Fraud pair detection (2-sum)
- K-sum for multiple transaction patterns
- Time-window analysis
- Duplicate transaction detection
- O(n) complexity for two-sum

**Key Classes**:
- `FraudDetector`: Main fraud detection engine
- `Transaction`: Transaction model
- `TwoSumResult`: Detection result

### Problem 10: Multi-Level Cache System
**Concepts**: LRU eviction, multiple hash tables, access patterns  
**Features**:
- 3-level cache hierarchy (L1/L2/L3)
- LRU (Least Recently Used) eviction
- Automatic promotion between levels
- Cache statistics and analytics
- 97%+ overall hit rate

**Key Classes**:
- `MultiLevelCache`: Main cache system
- `LRUCache`: Internal LRU implementation
- `CacheStats`: Statistics tracking

## Compilation & Execution

### Compile All
```bash
cd src
javac problem*//*.java
javac AllProblemsRunner.java
```

### Run All Demos
```bash
java AllProblemsRunner
```

### Run Specific Problem
```bash
java AllProblemsRunner 1    # Run Problem 1 only
java AllProblemsRunner 5    # Run Problem 5 only
java AllProblemsRunner all  # Run all problems
```

### Run Individual Demo
```bash
java problem1.Problem1Demo
java problem2.Problem2Demo
# ... etc
```

## Key Concepts Covered

### Hash Tables
- HashMap and ConcurrentHashMap
- O(1) average time complexity
- Collision resolution strategies
- Load factor management

### Advanced Topics
- Concurrency and thread safety
- LRU eviction policies
- TTL-based expiration
- Open addressing
- Trie integration with hash tables
- Real-time streaming data

### Design Patterns
- Singleton pattern
- Observer pattern for event processing
- Factory pattern for object creation
- Strategy pattern for different algorithms

## Performance Characteristics

| Problem | Lookup | Insert | Delete | Space | Special |
|---------|--------|--------|--------|-------|---------|
| 1 | O(1) | O(1) | - | O(n) | Thread-safe |
| 2 | O(1) | O(1) | O(1) | O(n) | Atomic ops |
| 3 | O(1) | O(1) | O(1) | O(n) | TTL-based |
| 4 | O(1)* | O(m) | - | O(m) | N-gram hash |
| 5 | O(1) | O(1) | - | O(n) | Real-time |
| 6 | O(1) | O(1) | - | O(n) | Token bucket |
| 7 | O(p)** | O(p) | - | O(m) | Trie hybrid |
| 8 | O(p)*** | O(p) | O(p) | O(n) | Linear probe |
| 9 | O(n) | O(1) | - | O(n) | K-sum |
| 10 | O(1) | O(1) | - | O(n) | 3-level LRU |

*m = number of n-grams  
**p = prefix length  
***p = number of probes

## Testing Scenarios

Each problem includes:
- Basic functionality tests
- Edge case handling
- Performance/stress tests
- Concurrent access tests
- Real-world simulation scenarios
- Statistical analysis

## Example Output

```
=== Problem 1: Social Media Username Availability Checker ===

Availability Checks:
checkAvailability("john_doe") → false (already taken)
checkAvailability("jane_smith") → true (available)

Alternative Username Suggestions:
Suggestions for 'john_doe':
  - john_doe1
  - john_doe2
  - john.doe
  - john_doe_
  - j0hn_doe

Most Attempted Usernames (Top 3):
  admin → 100 attempts
  user → 75 attempts
  test → 50 attempts
```

## Technology Stack
- **Language**: Java 11+
- **Threading**: Concurrent collections, ExecutorService
- **Data Structures**: HashMap, ConcurrentHashMap, LinkedHashMap, ArrayList, Set, Queue
- **Build**: Standard Java compilation

## Use Cases

1. **Social Media**: Username availability, trending topics
2. **E-commerce**: Inventory management, flash sales
3. **Networking**: DNS caching, rate limiting
4. **Academic**: Plagiarism detection
5. **Analytics**: Real-time dashboards, event streaming
6. **API Management**: Rate limiting, throttling
7. **Search**: Autocomplete, suggestions
8. **Parking**: Smart parking systems
9. **Finance**: Fraud detection, transaction analysis
10. **Systems**: Multi-level caching, CDN

## Complexity Analysis

### Time Complexity
- Most operations: **O(1)** average case for hash table operations
- Problem 4 (Plagiarism): **O(n + m)** where n = doc size, m = ngrams
- Problem 7 (Autocomplete): **O(p)** where p = prefix length
- Problem 8 (Parking): **O(1) to O(n)** depending on load factor
- Problem 9 (Two-sum): **O(n)** for two-sum, **O(n^(k-1))** for k-sum

### Space Complexity
- All problems: **O(n)** where n = number of entries
- Problem 10 (Multi-level): **O(10000 + 100000)** = **O(110000)** fixed

## Thread Safety

- Problem 1: ConcurrentHashMap
- Problem 2: Synchronized operations + AtomicInteger
- Problem 5: CopyOnWriteArrayList + ConcurrentHashMap
- Problem 10: LinkedHashMap with synchronized access

## Future Enhancements

1. Persistence layer (Database/Redis integration)
2. Distributed caching (Memcached/Redis cluster)
3. Advanced load balancing strategies
4. Machine learning for access prediction
5. Metrics export (Prometheus, Grafana)
6. REST API wrapper
7. GUI dashboard
8. Benchmark suite

## References

- "Data Structures Using Java" - DS course materials
- Java Collections Framework documentation
- System design interview preparation materials
- Big O notation and complexity analysis

## License
Educational purposes only

## Author Notes

These implementations demonstrate:
- Real-world problem solving
- Production-level code practices
- Performance optimization
- Concurrent programming
- Advanced data structure usage
- System design principles

Each solution is optimized for the specific use case while maintaining code clarity and maintainability.
