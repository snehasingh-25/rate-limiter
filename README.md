## Concepts Covered

This project is designed to understand rate limiting from both an algorithmic and systems perspective.

### Core Concepts

- **Concurrency & Thread Safety**
  - Handling many requests simultaneously.
  - Understanding threads, race conditions, mutual exclusion, locks, and atomic operations.

- **Data Structures & Algorithms**
  - Fixed Window
  - Sliding Window
  - Token Bucket
  - Leaky Bucket
  - Choosing an algorithm based on accuracy, memory, and performance.

- **Atomic Operations**
  - Preventing race conditions when multiple requests update shared state concurrently.
  - Understanding `synchronized`, `AtomicInteger`, and atomic operations.

### Distributed Systems

- **Distributed Rate Limiting**
  - Maintaining rate limits across multiple application servers.
  - Understanding why an in-memory rate limiter is insufficient when requests are distributed across instances.

- **Caching & Redis**
  - Using Redis to store counters and rate-limit state.
  - Exploring atomic Redis operations and TTL-based expiration.

- **Scalability**
  - Designing a rate limiter capable of handling millions of requests.
  - Understanding throughput, latency, memory usage, and contention.

- **Load Balancing**
  - Understanding how requests are distributed across multiple server instances.
  - Understanding how load balancing affects rate-limit state.

- **Fault Tolerance**
  - Deciding what should happen when the rate limiter or Redis becomes unavailable.
  - Exploring fail-open vs fail-closed strategies.

### API & System Design

- **API Design**
  - Defining limits by:
    - User ID
    - IP address
    - API key
    - Endpoint
    - Tenant

- **Configuration**
  - Different limits for different clients or endpoints.
  - Configurable request limits and time windows.

### Production Architecture

The project will progressively evolve from a simple in-memory implementation to a distributed architecture:

```text
Level 1
Single Java process
      ↓
In-memory rate limiter

Level 2
Multiple threads
      ↓
Thread-safe rate limiter

Level 3
Multiple servers
      ↓
Distributed rate limiter

Level 4
Redis
      ↓
Shared rate-limit state

Level 5
Load Balancer + Redis
      ↓
Scalable distributed rate limiter

Java Concurrency Concepts Learned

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
