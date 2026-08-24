package ratelimiter.fixedwindow;
import ratelimiter.RateLimiter;
import java.util.concurrent.ConcurrentHashMap;

public class FixedWindowRateLimiter implements RateLimiter {

    // Stores independent rate-limit state for every client.
    private final ConcurrentHashMap<String, ClientData> clients = new ConcurrentHashMap<>();

    private final int maxRequests;       // Maximum requests allowed in one window.
    private final long windowSizeMillis; // Duration of one window in milliseconds.

    // Configure the maximum requests and duration of each fixed window.
    FixedWindowRateLimiter(int maxRequests, long windowSizeMillis) {
        this.maxRequests = maxRequests;
        this.windowSizeMillis = windowSizeMillis;
    }

    // Stores the rate-limit state of one client.
    private static class ClientData {

        int requestCount; // Number of requests made in the current window.
        long windowStart; // Timestamp when the current window started.

        ClientData(long windowStart) {
            this.requestCount = 0;
            this.windowStart = windowStart;
        }
    }

    /*
     * A synchronized method provides coarse-grained locking and serializes all
     * clients. We instead synchronize on the per-client state so requests for
     * different clients can execute concurrently while requests for the same
     * client remain mutually exclusive.
     */

    @Override
    public boolean allowRequest(String clientId) {

        // Get existing client data or create it atomically if this is a new client.
        ClientData data = clients.computeIfAbsent(
                clientId,
                id -> new ClientData(System.currentTimeMillis())
        );

        /*
         * Scheduler decides who gets to run.
         * Locks decide who is allowed to enter a protected section.
         *
         * Only one thread can modify this client's state at a time.
         */
        synchronized (data) {

            long now = System.currentTimeMillis();

            // Start a new fixed window if the current window has expired.
            if (now - data.windowStart >= windowSizeMillis) {
                data.requestCount = 0;
                data.windowStart = now;
            }

            // Reject the request if the client has reached its limit.
            if (data.requestCount >= maxRequests) {
                return false;
            }

            /*
             * Artificial delay to increase the chance of thread interleaving.
             * Uncomment this and remove synchronized(data) to observe the race condition.
             */
            // for (int i = 0; i < 100000; i++) {
            //     Math.sqrt(i);
            // }

            // Request is allowed, so increment the client's request count.
            data.requestCount++;

            return true;
        }
    }
}