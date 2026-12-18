package practice.messageQueue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

public class MessageQueueDemoTest {
    private static final Pattern EVENT = Pattern.compile("\\S+ (sending|read) (-?\\d+)");

    public static void main(String[] args) throws Exception {
        run("more producers than consumers", () -> workload(8, 2, 3, 4));
        run("more consumers than producers", () -> workload(2, 8, 3, 4));
        run("capacity one blocks a second put until a take", MessageQueueDemoTest::capacityOne);
        run("10 producers send 1,000 messages each", () -> workload(10, 6, 1000, 32));
        run("zero producers and 15 consumers", () -> workload(0, 15, 0, 1));
        run("interrupt a producer blocked in put", MessageQueueDemoTest::interruptProducer);
        run("interrupt a consumer blocked in take", MessageQueueDemoTest::interruptConsumer);
        run("every message ID is consumed exactly once", () -> workload(6, 7, 80, 3));
    }

    private static List<Integer> workload(int producers, int consumers, int perProducer, int capacity)
            throws Exception {
        MessageQueueDemo demo = new MessageQueueDemo(capacity, false);
        List<Worker> readers = new ArrayList<>();
        for (int i = 0; i < consumers; i++) {
            readers.add(Worker.start(demo::readQueue));
        }

        // Each put gets a distinct ID. Include -1 as DATA to distinguish it from a typed END.
        List<Worker> writers = new ArrayList<>();
        for (int i = 0; i < producers; i++) {
            int first = i * perProducer - 1;
            writers.add(Worker.start(() -> {
                for (int id = first; id < first + perProducer; id++) {
                    send(demo, id);
                }
            }));
        }
        for (Worker writer : writers) {
            writer.join();
        }
        demo.finish(consumers);
        for (Worker reader : readers) {
            reader.join();
        }
        return IntStream.range(0, producers * perProducer).map(i -> i - 1).boxed().toList();
    }

    private static List<Integer> capacityOne() throws Exception {
        MessageQueueDemo demo = new MessageQueueDemo(1);
        send(demo, 10);
        Worker writer = Worker.start(() -> send(demo, 20));
        writer.awaitBlockedIn("put");
        Worker reader = Worker.start(demo::readQueue);
        writer.join();
        demo.finish(1);
        reader.join();
        return List.of(10, 20);
    }

    private static List<Integer> interruptProducer() throws Exception {
        MessageQueueDemo demo = new MessageQueueDemo(1);
        send(demo, 10);
        Worker writer = Worker.start(() -> {
            send(demo, 20);
            requireInterruptRestored();
        });
        writer.awaitBlockedIn("put");
        writer.thread().interrupt();
        writer.join();

        Worker reader = Worker.start(demo::readQueue);
        demo.finish(1);
        reader.join();
        return List.of(10);
    }

    private static List<Integer> interruptConsumer() throws Exception {
        MessageQueueDemo demo = new MessageQueueDemo(1);
        Worker reader = Worker.start(() -> {
            demo.readQueue();
            requireInterruptRestored();
        });
        reader.awaitBlockedIn("take");
        reader.thread().interrupt();
        reader.join();

        // A later message must still be available to a replacement consumer.
        send(demo, 30);
        Worker replacement = Worker.start(demo::readQueue);
        demo.finish(1);
        replacement.join();
        return List.of(30);
    }

    private static void send(MessageQueueDemo demo, int id) {
        demo.addNumber(new Message(MessageType.DATA, id));
    }

    private static void requireInterruptRestored() {
        if (!Thread.currentThread().isInterrupted()) {
            throw new AssertionError("Worker returned without its interrupt flag");
        }
    }

    private record Worker(Thread thread, FutureTask<Void> completion) {
        static Worker start(Runnable action) {
            FutureTask<Void> completion = new FutureTask<>(action, null);
            Thread thread = new Thread(completion);
            thread.start();
            return new Worker(thread, completion);
        }

        void join() throws Exception {
            thread.join();
            completion.get(); // Surface exceptions thrown on the worker thread.
        }

        void awaitBlockedIn(String operation) throws Exception {
            while (thread.isAlive()) {
                if (thread.getState() == Thread.State.WAITING &&
                        Arrays.stream(thread.getStackTrace()).anyMatch(frame ->
                                frame.getClassName().equals(LinkedBlockingQueue.class.getName()) &&
                                frame.getMethodName().equals(operation))) {
                    return;
                }
                Thread.sleep(1);
            }
            join();
            throw new AssertionError("Worker exited before blocking in " + operation);
        }
    }

    private static void run(String name, Callable<List<Integer>> scenario) throws Exception {
        PrintStream console = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            FutureTask<List<Integer>> result = new FutureTask<>(scenario);
            Thread runner = new Thread(result, "scenario");
            runner.setDaemon(true); // A blocked test and its workers cannot keep the JVM alive.
            runner.start();
            List<Integer> expected = result.get(20, TimeUnit.SECONDS);
            verifyEvents(expected, bytes.toString(StandardCharsets.UTF_8));
        } catch (TimeoutException e) {
            throw new AssertionError(name + " did not finish within 20 seconds", e);
        } catch (Exception | AssertionError e) {
            throw new AssertionError(name, e);
        } finally {
            System.setOut(console);
        }
        console.println("PASS " + name);
    }

    private static void verifyEvents(List<Integer> expected, String output) {
        List<Integer> sent = new ArrayList<>();
        List<Integer> read = new ArrayList<>();
        for (String line : output.lines().toList()) {
            Matcher event = EVENT.matcher(line);
            if (!event.matches()) {
                throw new AssertionError("Unexpected output: " + line);
            }
            List<Integer> events = event.group(1).equals("sending") ? sent : read;
            events.add(Integer.parseInt(event.group(2)));
        }
        // Logging a send happens after put, so its matching read can be logged first.
        sent.sort(Integer::compareTo);
        read.sort(Integer::compareTo);
        if (!expected.equals(sent) || !sent.equals(read)) {
            throw new AssertionError("Message IDs or multiplicities differ: expected " + expected.size()
                    + " sends and reads, observed " + sent.size() + " sends and " + read.size() + " reads");
        }
    }
}
