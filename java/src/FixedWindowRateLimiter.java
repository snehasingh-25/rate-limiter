import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class FixedWindowRateLimiter implements RateLimiter {
    private final ConcurrentHashMap<String, ClientData> clients=new ConcurrentHashMap<>();
    private final int maxRequests; // Maximum requests allowed in one window.
    private final long windowSizeMillis; // Duration of one window in milliseconds.

    FixedWindowRateLimiter(int maxRequests, long windowSizeMillis){
        this.maxRequests=maxRequests;
        this.windowSizeMillis=windowSizeMillis;
    }


    private static class ClientData{
        int requestCount; // Number of requests made in the current window.
        long windowStart; // Timestamp when the current window started.
        ClientData(long windowStart){
            this.requestCount=0;
            this.windowStart=windowStart;
        }

    }
    // A synchronized method provides coarse-grained locking and serializes all clients. I would instead synchronize on the per-client state so requests for different clients can execute concurrently while requests for the same client remain mutually exclusive.

    @Override
    public boolean allowRequest(String clientId) { 
       ClientData data=clients.computeIfAbsent(clientId, 
        id -> new ClientData(System.currentTimeMillis()));


        synchronized(data){
            long now=System.currentTimeMillis();
            if(now-data.windowStart >= windowSizeMillis){
                data.requestCount=0;
                data.windowStart=now;
            }
            if(data.requestCount>=maxRequests){
                return false;
            }
            data.requestCount++;
            return true;
        }
    }
    
}
