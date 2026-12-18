import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * LockDemo
 */
public class LockDemo {

    private final ReentrantLock lock = new ReentrantLock();
    public int count = 0;

    public void increment() {
        lock.lock();
        try {
            System.out.println("Thread running :" + Thread.currentThread().getName());
            count++;
        } finally{
            lock.unlock();
        }
    }

    public void unsafeIncrement() {
        // System.out.println("Thread running :" + Thread.currentThread().getName());
        count++;
    }

    public static void main(String[] args) throws InterruptedException {
        LockDemo lockDemo = new LockDemo();
        System.out.printf("Count :%d\n", lockDemo.count);
        int threadCount = 10;
        List<Thread> threads = new ArrayList<>(threadCount);
        int incrementsPerThread = 1;
        Runnable safeTask = () -> {
            for (int j = 0; j < incrementsPerThread; j++) {
                lockDemo.increment();
            }
        };

        for (int i = 1; i <= threadCount; i++) {
            Thread thread = new Thread(safeTask, "Thread-" + i);
            threads.add(thread);
        }
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.printf("Count :%d\n", lockDemo.count);

        lockDemo.count = 0;
        threads.clear();

        Runnable unsafeTask = () -> {
            for (int i = 0; i < incrementsPerThread; i++) {
                lockDemo.unsafeIncrement();
            }
        };

        for (int i = 1; i <= threadCount; i++) {
            Thread thread = new Thread(unsafeTask, "Thread-" + i);
            threads.add(thread);
        }
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.printf("Unsafe count (expected %,d, actual %,d)%n",
                threadCount * incrementsPerThread, lockDemo.count);
    }
}
