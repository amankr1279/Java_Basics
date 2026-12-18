package practice;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Alternate {
    int num = 0;
    int workers = 10;
    private final ReentrantLock lock = new ReentrantLock();
    private final List<Condition> turns = new ArrayList<>();

    public Alternate() {
        for (int i = 0; i < workers; i++) {
            Condition condition = lock.newCondition();
            turns.add(condition);
        }
    }

    public void printNum(int workerId) throws InterruptedException {

        lock.lock();
        try {
            while (num < 35) {
                // increment and print only if turn is there
                if ((num + 1) % workers == workerId) {
                    num += 1;
                    if (num == 35) {
                        // so that each worker knows that work is done now.
                        for (Condition turn : turns) {
                            turn.signalAll();
                        }
                    }
                    System.out.printf(String.format("Thread-%s and num:%d\n", Thread.currentThread().getName(), num));
                    // signal the next thread to pick up
                    turns.get((num + 1) % workers).signal();
                } else {
                    // wait for current thread to increase
                    turns.get(workerId).await();
                }
            }
        } finally {
            lock.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // 10 threads to print numbers alternately
        Alternate alternate = new Alternate();
        ExecutorService executor = Executors.newFixedThreadPool(alternate.workers);
        for (int i = 0; i < alternate.workers; i++) {
            int idx = i;
            Runnable task = () -> {
                try {
                    alternate.printNum(idx);
                } catch (InterruptedException e) {
                    
                }
            };
            executor.submit(task);
        }
        executor.shutdown();
        executor.awaitTermination(100, TimeUnit.SECONDS);

        System.out.println(alternate.num);
    }
}
