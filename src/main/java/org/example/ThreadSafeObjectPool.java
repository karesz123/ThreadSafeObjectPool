package org.example;

import java.util.*;
import java.util.concurrent.*;

public class ThreadSafeObjectPool<T> {

    private volatile boolean isShutdown = false;
    private final BlockingQueue<T> available;

    /**
     * @param initialObjects the objects to manage; pool size equals initialObjects.size()
     */
    public ThreadSafeObjectPool(Collection<T> initialObjects) {
        // We want a fair queue so borrowers are served in FIFO order
        this.available = new ArrayBlockingQueue<>(initialObjects.size(), true, initialObjects);
    }

    /**
     * Borrows an object, blocking if none available.
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    public T borrow() throws InterruptedException {
        if (isShutdown) {
            throw new IllegalStateException("Pool is shut down");
        }
        while (!isShutdown) {
            T object = available.poll(100, TimeUnit.MILLISECONDS);
            if (object != null) {
                return object;
            }
        }
        throw new InterruptedException("Pool shut down");
    }

    /**
     * Returns an object to the pool. If the pool is shut down, the object is discarded.
     */
    public void release(T object) {
        if (isShutdown) {
            return;
        }
        available.add(object);
    }

    /**
     * Shuts down the pool, waking up all waiting borrowers with an exception.
     * After this, borrow() throws an exception immediately.
     */
    public void shutdown() {
        isShutdown = true;
    }

    public int availableCount() {
        return available.size();
    }
}