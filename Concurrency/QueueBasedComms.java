import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class QueueBasedComms {
    private final BlockingQueue<Integer> queue = new LinkedBlockingQueue<Integer>(1000);
    // Poison Pill to ensure that all consumers close once queue is finished.
    private static final int END = -1;

    public void addNumber(Integer num) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));
            System.out.printf("%s sending %d%n", Thread.currentThread().getName(), num);
            queue.put(num);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void readQueue() {
        try {
            while (true) {
                Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));
                int num = queue.take();
                if (num == END) {
                    return;
                }
                System.out.printf("%s read %d%n", Thread.currentThread().getName(), num);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        QueueBasedComms comms = new QueueBasedComms();
        int producerCnt = 10;
        int consumerCnt = 15;
        List<Thread> producers = new ArrayList<>();
        List<Thread> consumers = new ArrayList<>();

        Runnable addTask = () -> {
            comms.addNumber((int)(Math.random() * 101));
        };

        Runnable readTask = () -> {
            comms.readQueue();
        };

        for (int i = 0; i < producerCnt; i++) {
            Thread t = new Thread(addTask, String.format("Producer-%d", i + 1));
            producers.add(t);
        }

        for (int i = 0; i < consumerCnt; i++) {
            Thread t = new Thread(readTask, String.format("Consumer-%d", i + 1));
            consumers.add(t);
        }

        for (Thread thread : producers) {
            thread.start();
        }
        for (Thread thread : consumers) {
            thread.start();
        }

        for (Thread thread : producers) {
            thread.join();
        }

        for (int i = 0; i < consumerCnt; i++) {
            comms.queue.put(END);
        }

        for (Thread thread : consumers) {
            thread.join();
        }

        System.out.println("Queue size :" + String.valueOf(comms.queue.size()));
    }
}
