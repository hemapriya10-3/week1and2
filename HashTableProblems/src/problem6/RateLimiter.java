package problem6;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Problem 6: Distributed Rate Limiter for API Gateway
 * 
 * Implements a token bucket rate limiter to enforce per-client request limits.
 * Handles 1000 requests per hour per client with O(1) lookup.
 */
public class RateLimiter {
    private final ConcurrentHashMap<String, TokenBucket> buckets;
    private final long maxTokens;
    private final long refillRate;  // tokens per millisecond
    private final long refillInterval;  // milliseconds
    
    /**
     * Token bucket for rate limiting
     */
    public static class TokenBucket {
        public long tokens;
        public long lastRefillTime;
        public long maxTokens;
        public long refillRate;
        
        public TokenBucket(long maxTokens, long refillRate) {
            this.tokens = maxTokens;
            this.lastRefillTime = System.currentTimeMillis();
            this.maxTokens = maxTokens;
            this.refillRate = refillRate;
        }
        
        /**
         * Refill tokens based on elapsed time
         */
        public void refill() {
            long now = System.currentTimeMillis();
            long elapsedMs = now - lastRefillTime;
            long tokensToAdd = elapsedMs * refillRate / 1000;  // milliseconds to seconds
            
            tokens = Math.min(maxTokens, tokens + tokensToAdd);
            lastRefillTime = now;
        }
        
        /**
         * Try to consume tokens
         */
        public boolean tryConsume(long tokensNeeded) {
            refill();
            if (tokens >= tokensNeeded) {
                tokens -= tokensNeeded;
                return true;
            }
            return false;
        }
        
        /**
         * Get remaining milliseconds until refill
         */
        public long getRetryAfterMs() {
            long tokensNeeded = 1;
            refill();
            if (tokens < tokensNeeded) {
                return (tokensNeeded - tokens) * 1000 / refillRate;
            }
            return 0;
        }
    }
    
    /**
     * Rate limit check result
     */
    public static class RateLimitResult {
        public boolean allowed;
        public long remainingRequests;
        public long retryAfterSeconds;
        public long windowResetTime;
        
        public RateLimitResult(boolean allowed, long remaining, long retryAfter, long resetTime) {
            this.allowed = allowed;
            this.remainingRequests = remaining;
            this.retryAfterSeconds = retryAfter;
            this.windowResetTime = resetTime;
        }
        
        @Override
        public String toString() {
            if (allowed) {
                return String.format("Allowed (%d requests remaining)", remainingRequests);
            } else {
                return String.format("Denied (%d requests remaining, retry after %d seconds)",
                    remainingRequests, retryAfterSeconds);
            }
        }
    }
    
    /**
     * Constructor: 1000 requests per hour = ~0.278 requests per second
     */
    public RateLimiter(long requestsPerHour) {
        this.buckets = new ConcurrentHashMap<>();
        this.maxTokens = requestsPerHour;
        this.refillRate = requestsPerHour;  // tokens per hour
        this.refillInterval = 3600000;  // 1 hour in milliseconds
    }
    
    /**
     * Initialize client with default limit (1000 requests/hour)
     */
    public void initializeClient(String clientId) {
        initializeClient(clientId, 1000);
    }
    
    /**
     * Initialize client with custom request limit
     */
    public void initializeClient(String clientId, long requestsPerHour) {
        buckets.putIfAbsent(clientId, new TokenBucket(requestsPerHour, requestsPerHour));
    }
    
    /**
     * Check rate limit - O(1) operation
     */
    public RateLimitResult checkRateLimit(String clientId) {
        return checkRateLimit(clientId, 1);
    }
    
    /**
     * Check rate limit with custom token consumption
     */
    public RateLimitResult checkRateLimit(String clientId, long tokensNeeded) {
        // Initialize if not exists
        TokenBucket bucket = buckets.computeIfAbsent(clientId, 
            k -> new TokenBucket(1000, 1000));
        
        synchronized (bucket) {
            bucket.refill();
            
            if (bucket.tryConsume(tokensNeeded)) {
                // Request allowed
                return new RateLimitResult(true, bucket.tokens, 0, 
                    System.currentTimeMillis() + 3600000);
            } else {
                // Request denied
                long retryAfter = bucket.getRetryAfterMs() / 1000;
                return new RateLimitResult(false, bucket.tokens, retryAfter,
                    System.currentTimeMillis() + 3600000);
            }
        }
    }
    
    /**
     * Get detailed status for a client
     */
    public ClientStatus getClientStatus(String clientId) {
        TokenBucket bucket = buckets.get(clientId);
        if (bucket == null) {
            return new ClientStatus(clientId, "Not initialized");
        }
        
        synchronized (bucket) {
            bucket.refill();
            return new ClientStatus(clientId, bucket.tokens, bucket.maxTokens);
        }
    }
    
    /**
     * Client status information
     */
    public static class ClientStatus {
        public String clientId;
        public long tokensAvailable;
        public long maxTokens;
        public String status;
        
        public ClientStatus(String clientId, String status) {
            this.clientId = clientId;
            this.status = status;
        }
        
        public ClientStatus(String clientId, long tokensAvailable, long maxTokens) {
            this.clientId = clientId;
            this.tokensAvailable = tokensAvailable;
            this.maxTokens = maxTokens;
            this.status = "Active";
        }
        
        @Override
        public String toString() {
            return String.format("Client: %s | Status: %s | Tokens: %d/%d",
                clientId, status, tokensAvailable, maxTokens);
        }
    }
    
    /**
     * Get all client statuses
     */
    public List<ClientStatus> getAllClientStatuses() {
        List<ClientStatus> statuses = new ArrayList<>();
        for (String clientId : buckets.keySet()) {
            statuses.add(getClientStatus(clientId));
        }
        return statuses;
    }
    
    /**
     * Reset bucket for a client
     */
    public void resetClient(String clientId) {
        TokenBucket bucket = buckets.get(clientId);
        if (bucket != null) {
            synchronized (bucket) {
                bucket.tokens = bucket.maxTokens;
                bucket.lastRefillTime = System.currentTimeMillis();
            }
        }
    }
}
