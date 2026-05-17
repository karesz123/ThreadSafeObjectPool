package org.example;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.catchThrowable;

class ThreadSafeObjectPoolTest {

    @Test
    public void givenNonEmptyPoolWhenBorrowThenReceiveObject() throws InterruptedException {
        ThreadSafeObjectPool<String> pool = new ThreadSafeObjectPool<>(List.of("A", "B", "C"));

        String borrowed = pool.borrow();

        assertThat(borrowed).isNotNull();
    }

    @Test
    public void givenNonEmptyPoolAndMultipleConsumerWhenBorrowConcurrentlyThenReceiveObject() throws InterruptedException {
        ThreadSafeObjectPool<String> pool = new ThreadSafeObjectPool<>(List.of("A", "B"));
        BlockingQueue<String> borrowedObjects = new LinkedBlockingQueue<>();
        CountDownLatch latch = new CountDownLatch(1);
        Thread consumer1 = new Thread(() -> {
            try {
                latch.await();
                borrowedObjects.add(pool.borrow());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        );
        Thread consumer2 = new Thread(() -> {
            try {
                latch.await();
                borrowedObjects.add(pool.borrow());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        consumer1.start();
        consumer2.start();
        latch.countDown();
        Thread.sleep(100);

        assertThat(borrowedObjects.size()).isEqualTo(2);
    }

    @Test
    public void givenEmptyPoolAndMultipleConsumerWhenBorrowConcurrentlyThenReceiveObject() throws InterruptedException {
        ThreadSafeObjectPool<String> pool = new ThreadSafeObjectPool<>(List.of("A"));
        pool.borrow();
        Thread consumer = new Thread(() -> {
            try {
                pool.borrow();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        );

        consumer.start();
        Thread.sleep(150);

        assertThat(consumer.getState()).isIn(Thread.State.WAITING, Thread.State.TIMED_WAITING);
    }

    @Test
    public void givenEmptyPoolWhenConsumerReleaseThenReleasedObjectPutback() throws InterruptedException {
        ThreadSafeObjectPool<String> pool = new ThreadSafeObjectPool<>(List.of("A"));
        String borrowed = pool.borrow();

        pool.release(borrowed);

        assertThat(pool.availableCount()).isEqualTo(1);
    }

    @Test
    public void givenMultipleConsumersWhenReleaseConcurrentlyThenAllObjectsPutBack() throws InterruptedException {
        ThreadSafeObjectPool<String> pool = new ThreadSafeObjectPool<>(List.of("A", "B", "C"));
        String a = pool.borrow();
        String b = pool.borrow();
        String c = pool.borrow();

        CountDownLatch latch = new CountDownLatch(1);
        Thread t1 = new Thread(() -> {
            try {
                latch.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            pool.release(a); });
        Thread t2 = new Thread(() -> {
            try {
                latch.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            pool.release(b); });
        Thread t3 = new Thread(() -> {
            try {
                latch.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            pool.release(c); });

        t1.start(); t2.start(); t3.start();
        latch.countDown(); // release all 3 threads at the same time
        t1.join(); t2.join(); t3.join();

        assertThat(pool.availableCount()).isEqualTo(3);
    }

    @Test
    public void givenPoolWhenShutdownThenBorrowThrowsException() throws InterruptedException {
        ThreadSafeObjectPool<String> pool = new ThreadSafeObjectPool<>(List.of("A"));
        pool.shutdown();

        Throwable throwable = catchThrowable(pool::borrow);

        assertThat(throwable).isInstanceOf(IllegalStateException.class);
    }

    @Test
    public void givenPoolWithWaitingBorrowerWhenShutdownThenBorrowerInterrupted() throws InterruptedException {
        AtomicReference<Throwable> throwable = new AtomicReference<>();
        ThreadSafeObjectPool<String> pool = new ThreadSafeObjectPool<>(List.of("A"));
        pool.borrow();
        Thread borrower = new Thread(() -> throwable.set(catchThrowable(pool::borrow)));
        borrower.start();
        Thread.sleep(100);

        pool.shutdown();
        borrower.join();

        assertThat(throwable.get()).isInstanceOf(InterruptedException.class);
        assertThat(borrower.getState()).isEqualTo(Thread.State.TERMINATED);
    }

    @Test
    public void givenFullPoolWhenReleasingThenThrowsException() throws InterruptedException {
        ThreadSafeObjectPool<String> pool = new ThreadSafeObjectPool<>(List.of("A", "B"));

        Throwable throwable = catchThrowable(() -> pool.release("C"));

        assertThat(throwable).isInstanceOf(IllegalStateException.class);
    }

}