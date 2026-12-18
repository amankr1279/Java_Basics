package practice.messageQueue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class MessageQueueDemo {
    private final BlockingQueue<Message> queue;
    private final boolean simulateDelay;
    // Poison Pill to ensure that all consumers close once queue is finished.
    private static final int END = -1;

    public MessageQueueDemo(int capacity) {
        this(capacity, true);
    }

    MessageQueueDemo(int capacity, boolean simulateDelay) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity cannot be <= 0");
        }
        this.queue = new LinkedBlockingQueue<Message>(capacity);
        this.simulateDelay = simulateDelay;
    }

    public MessageQueueDemo() {
        this(Integer.MAX_VALUE);
    }

    private void pause() throws InterruptedException {
        if (simulateDelay) {
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));
        }
    }

    public void addNumber(Message message) {
        try {
            pause();
            queue.put(message);
            System.out.printf("%s sending %d%n", Thread.currentThread().getName(), message.value());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void readQueue() {
        try {
            while (true) {
                pause();
                Message message = queue.take();
                if (message.type().equals(MessageType.END)) {
                    return;
                }
                System.out.printf("%s read %d%n", Thread.currentThread().getName(), message.value());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // add poison pills for each consumer
    public void finish(int consumerCount) throws InterruptedException {
        for (int i = 0; i < consumerCount; i++) {
            queue.put(new Message(MessageType.END, END));
        }
    }

    public static void main(String[] args) throws InterruptedException {
        MessageQueueDemo comms = new MessageQueueDemo(3);
        int producerCnt = 10;
        int consumerCnt = 15;
        List<Thread> producers = new ArrayList<>();
        List<Thread> consumers = new ArrayList<>();

        Runnable addTask = () -> {
            comms.addNumber(new Message(MessageType.DATA, (int)(Math.random() * 101)));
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

        comms.finish(consumerCnt);

        for (Thread thread : consumers) {
            thread.join();
        }

        System.out.println("Queue size :" + String.valueOf(comms.queue.size()));
    }
}
