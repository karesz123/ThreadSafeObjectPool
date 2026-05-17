# Thread-Safe Object Pool

A generic, thread-safe object pool implementation in Java.

## Overview

An object pool manages a fixed set of reusable objects. Instead of creating and destroying objects repeatedly, consumers **borrow** an object, use it, and **release** it back to the pool. This is useful for expensive-to-create resources such as database connections, threads, or network sockets.

## Features

- **Thread-safe** — multiple threads can borrow and release concurrently without data races
- **Blocking borrow** — if no object is available, the calling thread waits until one is released
- **Fair ordering** — threads are served in FIFO order, preventing starvation
- **Graceful shutdown** — waiting threads are woken up and receive an exception when the pool is shut down

## API

```java
// Create a pool with a fixed set of objects
ThreadSafeObjectPool<MyObject> pool = new ThreadSafeObjectPool<>(List.of(obj1, obj2, obj3));

// Borrow an object (blocks if none available)
MyObject obj = pool.borrow();

// Use the object...

// Return it to the pool
pool.release(obj);

// Shut down the pool (wakes up all waiting threads)
pool.shutdown();
```

## Error Handling

- `borrow()` throws `IllegalStateException` if the pool is already shut down
- `borrow()` throws `InterruptedException` if the pool is shut down while the thread is waiting
- `release()` silently discards the object if the pool is shut down

## Running Tests

```bash
./gradlew test
```

## Requirements

- Java 17+
- Gradle 8+

