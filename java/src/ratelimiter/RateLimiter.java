package ratelimiter;
public interface RateLimiter {
    //defines common contract that every rate limiter should follow
    boolean allowRequest(String clientId); 
}
