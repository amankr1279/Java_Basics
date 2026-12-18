package practice.threadPool;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class ThreadPoolDemo {
    private volatile boolean isShutDown = false;
    private final BlockingQueue<Runnable> queue;
    private final int poolSize;
    private final List<Thread> workers;
    private final int queueCapacity;
    private final Runnable finalTask = () -> {}; // empty function;

    public ThreadPoolDemo(int poolSize, int queueCapacity) {
        if (poolSize <= 0 || queueCapacity <= 0) {
            throw new IllegalArgumentException("poolSize and queue size must be > 0");
        }
        this.poolSize = poolSize;
        this.workers = new ArrayList<Thread>();
        this.queueCapacity = queueCapacity;
        this.queue = new LinkedBlockingQueue<Runnable>(queueCapacity + poolSize);
        // 1 extra END task for each thread

        for (int i = 0; i < poolSize; i++) {
            Thread thread = new Thread(() -> execute(), "worker-" + i);
            workers.add(thread);
            thread.start();
        }
    }

    public synchronized Future<?> submit(Runnable task) {
        FutureTask<Void> futureTask = new FutureTask<>(task, null);
        enqueue(futureTask);
        return futureTask;
    }

    private void enqueue(Runnable task) {
        if (isShutdown()) {
            throw new RejectedExecutionException("Cannot accept tasks anymore");
        }
        if (queue.size() >= this.queueCapacity) {
            throw new RejectedExecutionException("Queue is full");
        }
        queue.add(task);
    }

    public synchronized <T> Future<T> submit(Callable<T> task) {
        FutureTask<T> futureTask = new FutureTask<T>(task);
        enqueue(futureTask);
        return futureTask;
    }

    public synchronized void shutdown() {
        if (isShutDown) {
            return;
        }
        for (int i = 0; i < poolSize; i++) {
            queue.add(finalTask);
        }
        this.isShutDown = true;
    }

    public synchronized <T> void shutdownNow() throws InterruptedException {
        if (isShutDown) {
            return ;
        }

        // remove unfinished tasks
        for (Runnable task : queue) {
            if (task != finalTask) {
                queue.remove(task);
            } 
        }

        // interrupt running tasks
        for (Thread thread : workers) {
            if (thread.isAlive()) {
                thread.interrupt();
            }
        }
        
        // shutdown all workers
        shutdown();

    }

    public boolean isShutdown() {
        return this.isShutDown;
    }

    public boolean isTerminated() {
        if (!isShutdown()) {
            return false;
        }
        for (Thread thread : workers) {
            if (thread.isAlive()) {
                return false;
            }
        }
        return queue.isEmpty();
    }

    private void execute() {
        while (true) {
            try {
                Runnable task = queue.take();
                if (task == finalTask) {
                    return;
                }
                try {
                    task.run();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } catch (InterruptedException e) {
                continue;
            }
        }
    }

    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        long startTime = System.nanoTime();
        long duration = Math.min(unit.toNanos(timeout), TimeUnit.DAYS.toNanos(1));
        if (duration <= 0) {
            return isTerminated();
        }

        for (Thread thread : workers) {
            long currentTime = System.nanoTime();
            long remainingTime = duration - (currentTime - startTime);
            if (remainingTime <= 0) {
                return isTerminated();
            }
            if (!thread.join(Duration.ofNanos(remainingTime))) {
                return isTerminated();
            }
        }
        return isTerminated();
    }

    public static void main(String[] args) throws InterruptedException {
        ThreadPoolDemo pool = new ThreadPoolDemo(10, 8);
        List<Future<?>> futures = new ArrayList<Future<?>>();

        // failure task
        Future<Object> f = pool.submit(() -> {
            System.out.println("Failure Task");
            throw new RuntimeException("Task failed");
        });
        futures.add(f);
        
        for (int i = 1; i <= 11; i++) {
            int idx = i;
            Runnable task1 = () -> {
                try {
                    System.out.println("Task #" + idx);
                    Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));
                } catch (InterruptedException e) {}
            };
            Callable<Integer> task2 = () -> {
                try {
                    System.out.println("Task #" + idx);
                    Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));
                    
                } catch (InterruptedException e) {}
                return idx;
            };

            try {
                if (i % 3 == 0) {
                    futures.add(pool.submit(task2));
                } else {
                    futures.add(pool.submit(task1));
                }
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }

        pool.shutdown();
        pool.awaitTermination(100, TimeUnit.SECONDS);
        
        for (int i = 0; i < futures.size(); i++) {
            Future<?> future = futures.get(i);
            if (i == 3) {
                future.cancel(false);
            }
            try {
                System.out.println(future.get());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;

            } catch (ExecutionException e) {
                System.out.println(e.getCause());

            } catch (CancellationException e) {
                System.out.println("Task cancelled");
            }
        }

    }
    
}
