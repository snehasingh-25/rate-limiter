package ratelimiter.fixedwindow;
import java.util.concurrent.atomic.AtomicInteger;
import ratelimiter.RateLimiter;

public class FixedWindowDemo {

    public static void main(String[] args) throws InterruptedException {

        // Allow a maximum of 5 requests every 10 seconds.
        RateLimiter limiter = new FixedWindowRateLimiter(5, 10_000);

        // Pretend 100 requests arrive at almost the same time.
        Thread[] threads = new Thread[100];

        /*
         * The int[] allowed was only a workaround to let the lambda
         * modify a local variable.
         *
         * AtomicInteger is designed for thread-safe counter updates.
         */
        AtomicInteger allowed = new AtomicInteger(0);

        for (int i = 0; i < 100; i++) {

            threads[i] = new Thread(() -> {
                // Each thread represents one incoming request.

                if (limiter.allowRequest("alice")) {
                    // Increment the counter only if the request is allowed.
                    allowed.incrementAndGet();
                }
            });

            // Start the worker thread.
            threads[i].start();
        }

        for (Thread thread : threads) {
            // Main thread waits for every worker thread to finish.
            thread.join();
        }

        // All threads have finished, so print the final count.
        System.out.println("Allowed requests: " + allowed.get());
    }
}