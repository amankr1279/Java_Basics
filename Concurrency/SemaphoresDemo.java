import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class SemaphoresDemo {
    private int limit = 10;
    private Semaphore semaphore = new Semaphore(limit);

    public void beginSession() throws InterruptedException {
        semaphore.acquire();
        try {
            // do some work
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));
        } finally {
            semaphore.release();
        }
    }

    public int getCurrentSessions() {
        return limit - semaphore.availablePermits();
    }

    public static void main(String[] args) throws InterruptedException {
        SemaphoresDemo demo = new SemaphoresDemo();
        // Some threads try to begin sessions
        ExecutorService pool = Executors.newFixedThreadPool(20);
        Runnable task = () -> {
            try {
                demo.beginSession();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        for (int i = 0; i < 50; i++) {
            pool.submit(task);
        }
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        System.out.println("Current sessions count :" + String.valueOf(demo.getCurrentSessions()));

    }
}
