📝 New Problem: ThreadSafeObjectPool
You need to build a thread‑safe object pool that manages a fixed number of reusable objects (e.g., database connections, network sockets).
Clients borrow an object, use it, and return it. The pool must limit concurrency and support graceful shutdown.

Full requirements
borrow()
– Returns an object from the pool.
– If no object is available, the calling thread blocks until one is returned.
– Objects must be handed out fairly to waiting threads (starvation is unacceptable).

release(T object)
– Returns a previously borrowed object to the pool.
– If the pool is shut down, the object is not re‑added and the method does nothing.

shutdown()
– Marks the pool as shut down.
– No new borrows are allowed; waiting threads are woken up and receive an exception.
– All previously borrowed objects that are eventually returned will be discarded (or cleaned up).

Bounded capacity
– The pool is created with a fixed number of objects.
– The total number of borrowable objects never exceeds this capacity.

Thread safety & performance
– Must handle concurrent borrow() and release() calls correctly.
– Minimise contention and avoid busy‑waiting.