# Fixed Window Rate Limiter

A thread-safe implementation of the **Fixed Window Rate Limiting** algorithm in Java.

The goal of this implementation is to understand rate limiting fundamentals along with Java concurrency concepts such as threads, race conditions, synchronization, and concurrent collections.

## Problem Statement

A rate limiter controls how many requests a client can make within a specific time period.

For example:

- Maximum requests: `5`
- Window duration: `10 seconds`

A client can make at most 5 requests during each fixed 10-second window.

```text
10:00:00 ─────────────── 10:00:09
        Maximum 5 requests

10:00:10 ─────────────── 10:00:19
        Maximum 5 requests

Each client has an independent rate limit identified by a unique `clientId`.

## Architecture

```text
                    RateLimiter
                         │
                         │ interface
                         ▼
              FixedWindowRateLimiter
                         │
                         ▼
              ConcurrentHashMap
                         │
              ┌──────────┴──────────┐
              ▼                     ▼
          "alice"                 "bob"
              │                     │
              ▼                     ▼
         ClientData            ClientData
         ├─ count              ├─ count
         └─ windowStart         └─ windowStart
```

## Core Components

### `RateLimiter`

Defines the common contract for all rate-limiting algorithms.

```java
public interface RateLimiter {
    boolean allowRequest(String clientId);
}
```

Future implementations such as Sliding Window and Token Bucket will follow the same interface.

### `FixedWindowRateLimiter`

Maintains a separate rate-limit state for every client.

```java
ConcurrentHashMap<String, ClientData>
```

This provides:

```text
clientId → ClientData
```

### `ClientData`

Stores the state required by the Fixed Window algorithm:

```text
requestCount → number of requests in current window
windowStart  → start timestamp of current window
```

## Algorithm

For every incoming request:

```text
Request
   │
   ▼
Find client state
   │
   ├── Client doesn't exist
   │       ↓
   │   Create ClientData
   │
   ▼
Check whether window expired
   │
   ├── Yes → Reset count and start new window
   │
   └── No
   │
   ▼
Check request count
   │
   ├── count >= limit → REJECT
   │
   └── count < limit
            ↓
        increment count
            ↓
          ALLOW
```

## Concurrency

The rate limiter is designed to handle concurrent requests.

### Why `ConcurrentHashMap`?

Multiple threads can access the client map simultaneously.

```java
ConcurrentHashMap<String, ClientData>
```

is used instead of a normal `HashMap`.

### Why `computeIfAbsent()`?

A new client needs a `ClientData` object.

```java
ClientData data = clients.computeIfAbsent(
    clientId,
    id -> new ClientData(System.currentTimeMillis())
);
```

This means:

> Get the existing value, or atomically create it if the client doesn't exist.

### Why `synchronized(data)`?

`ConcurrentHashMap` protects the map, but it does not automatically make operations on `ClientData` atomic.

This sequence:

```text
check count
    ↓
increment count
```

can suffer from a race condition.

Therefore, we synchronize on the individual client's state:

```java
synchronized (data) {
    // rate-limit logic
}
```

This provides **fine-grained locking**.

```text
Alice → ClientData A → Lock A

Bob   → ClientData B → Lock B
```

Alice's requests are synchronized with each other, but Alice does not block Bob.

## Race Condition

Without synchronization, two threads can observe the same request count:

```text
Current count = 4
Limit = 5

Thread A → reads 4
Thread B → reads 4

Thread A → 4 < 5 → ALLOW
Thread B → 4 < 5 → ALLOW

Both increment
```

The limiter may therefore allow more than 5 requests.

This was reproduced experimentally by introducing an artificial delay between the check and increment.

Example results:

```text
Allowed requests: 22
Allowed requests: 16
Allowed requests: 20
Allowed requests: 14
```

With proper synchronization:

```text
Allowed requests: 5
```

This demonstrates that:

> A thread-safe collection does not automatically make the entire algorithm thread-safe.

## Java Concurrency Concepts Learned

This implementation introduces:

* **Threads** — Independent units of execution that can run concurrently within a program.
* **`Thread.start()`** — Starts a new thread and causes its `run()` method to execute concurrently.
* **`Thread.join()`** — Makes the current thread wait until another thread finishes.
* **`InterruptedException`** — Signals that a thread waiting or sleeping has been interrupted by another thread.
* **Race condition** — A bug where the result depends on the unpredictable timing/interleaving of multiple threads accessing shared data.
* **Critical section** — A section of code that accesses shared data and must not be executed by multiple threads simultaneously.
* **Mutual exclusion** — Ensures that only one thread at a time can access a protected critical section.
* **`synchronized`** — Java mechanism that provides mutual exclusion by allowing only one thread to hold a particular monitor lock at a time.
* **Coarse-grained locking** — Using one large lock to protect many resources, which is simpler but reduces concurrency.
* **Fine-grained locking** — Using separate locks for separate resources, allowing unrelated operations to execute concurrently.
* **`ConcurrentHashMap`** — A thread-safe map designed to allow concurrent reads and updates without locking the entire map.
* **`computeIfAbsent()`** — Gets a value for a key or atomically creates and stores one if the key doesn't already exist.
* **`AtomicInteger`** — A thread-safe integer that supports atomic operations such as incrementing without explicit synchronization.
* **Thread scheduling and interleaving** — The OS/JVM decides when threads run, causing their instructions to execute in an unpredictable interleaved order.


## Time Complexity

For each request:

```text
Average Time: O(1)
```

Operations such as map lookup, client creation, counter update, and window validation are constant-time on average.

## Space Complexity

```text
Space: O(C)
```

where `C` is the number of unique clients currently stored by the rate limiter.

Each client requires one `ClientData` object.

## Advantages

* Simple to implement
* Very fast
* O(1) average request processing
* Low memory usage
* Easy to understand
* Thread-safe with per-client synchronization

## Limitation: Boundary Burst

Fixed Window has a boundary problem.

Suppose:

```text
Limit = 5 requests
Window = 10 seconds
```

A client can make:

```text
10:00:08 → 5 requests
10:00:10 → 5 requests
```

The client made 10 requests in approximately 2 seconds.

This happens because the requests belong to two different fixed windows.

```text
Window 1                 Window 2

┌──────────────┐         ┌──────────────┐
│  5 requests  │         │  5 requests  │
└──────────────┘         └──────────────┘
       ↑                       ↑
   10:00:08                10:00:10
```

Therefore, Fixed Window does not provide a smooth limit over every rolling time interval.

This limitation motivates the next implementation:

```text
Fixed Window
     ↓
Boundary burst problem
     ↓
Sliding Window
````