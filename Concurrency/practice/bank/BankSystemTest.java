package practice.bank;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class BankSystemTest {
    private static final ExecutorService workers = Executors.newVirtualThreadPerTaskExecutor();

    public static void main(String[] args) throws Exception {
        try {
            run("Alice and Charlie both send to Bob", BankSystemTest::sharedRecipient);
            run("independent transfers update all four accounts", BankSystemTest::independentTransfers);
            run("insufficient funds leave both balances intact", BankSystemTest::insufficientFunds);
            run("100 concurrent transfers", BankSystemTest::stressTransfers);
        } finally {
            workers.shutdownNow();
        }
    }

    private static void sharedRecipient() throws Exception {
        BankSystem bank = new BankSystem();
        bank.deposit("Alice", 100);
        bank.deposit("Charlie", 80);
        bank.deposit("Bob", 10);

        runTogether(List.of(
                () -> bank.sendMoney("Alice", "Bob", 30),
                () -> bank.sendMoney("Charlie", "Bob", 45)));

        assertBalance(bank, "Alice", 70);
        assertBalance(bank, "Charlie", 35);
        assertBalance(bank, "Bob", 85);
    }

    private static void independentTransfers() throws Exception {
        BankSystem bank = new BankSystem();
        bank.deposit("Alice", 100);
        bank.deposit("Bob", 10);
        bank.deposit("Charlie", 80);
        bank.deposit("David", 5);

        runTogether(List.of(
                () -> bank.sendMoney("Alice", "Bob", 25),
                () -> bank.sendMoney("Charlie", "David", 40)));

        assertBalance(bank, "Alice", 75);
        assertBalance(bank, "Bob", 35);
        assertBalance(bank, "Charlie", 40);
        assertBalance(bank, "David", 45);
    }

    private static void insufficientFunds() throws Exception {
        BankSystem bank = new BankSystem();
        bank.deposit("Alice", 100);
        bank.deposit("Bob", 10);

        PrintStream original = System.err;
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(errors, true, StandardCharsets.UTF_8)) {
            System.setErr(capture);
            bank.sendMoney("Alice", "Bob", 101);
        } finally {
            System.setErr(original);
        }
        if (!errors.toString(StandardCharsets.UTF_8).contains("Transfer failed from Alice to Bob for 101")) {
            throw new AssertionError("Expected the rejected transfer to be logged");
        }
        assertBalance(bank, "Alice", 100);
        assertBalance(bank, "Bob", 10);
    }

    private static void stressTransfers() throws Exception {
        BankSystem bank = new BankSystem();
        bank.deposit("Alice", 5000);
        bank.deposit("Bob", 5000);
        List<Runnable> transfers = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            transfers.add(() -> bank.sendMoney("Alice", "Bob", 100));
            transfers.add(() -> bank.sendMoney("Bob", "Alice", 1));
        }
        runTogether(transfers);
        // Even all 50 reverse transfers cannot offset a single missed transfer of 100.
        assertBalance(bank, "Alice", 50);
        assertBalance(bank, "Bob", 9950);
    }

    private static void runTogether(List<Runnable> transfers) throws Exception {
        List<Future<?>> results = new ArrayList<>();
        for (Runnable transfer : transfers) {
            results.add(workers.submit(transfer));
        }
        for (Future<?> result : results) {
            result.get();
        }
    }

    private static void assertBalance(BankSystem bank, String user, int expected) throws Exception {
        int actual = bank.getBalance(user);
        if (actual != expected) {
            throw new AssertionError(user + " expected " + expected + ", got " + actual);
        }
    }

    @FunctionalInterface
    private interface TestCase {
        void run() throws Exception;
    }

    private static void run(String name, TestCase test) throws Exception {
        Future<?> result = workers.submit(() -> {
            test.run();
            return null;
        });
        try {
            result.get(10, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            throw new AssertionError(name + " did not finish within 10 seconds", e);
        } catch (ExecutionException e) {
            throw new AssertionError(name, e.getCause());
        }
        System.out.println("PASS " + name);
    }
}
