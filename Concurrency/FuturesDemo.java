import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class FuturesDemo {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        ExecutorService executor = new ThreadPoolExecutor(
            5, 10, 60, TimeUnit.SECONDS, new LinkedBlockingDeque<>());

        // Submit one task and wait for its result with Future.get().
        Future<Integer> future = executor.submit(() -> 11 + 20);
        int result = future.get();
        System.out.println("Result:" + String.valueOf(result));

        // Use thenAccept to print the value when the calculation finishes.
        CompletableFuture<Void> printed = CompletableFuture
            .supplyAsync(() -> 11 + 23, executor)
            .thenAccept(System.out::println);

        // Use invokeAll to wait for the whole batch, then print results in submission order.
        List<Callable<Integer>> tasks = List.of(
            () -> 10,
            () -> 20,
            () -> 30
        );
        List<Future<Integer>> futures = executor.invokeAll(tasks);
        for (Future<Integer> f : futures) {
            System.out.println(f.get());
        }
        printed.join();
        
        executor.close();

        // Use supplyAsync to compute the starting value shared by the next three examples.
        CompletableFuture<Integer> completableFuture = CompletableFuture.supplyAsync(() -> 13);

        // Use thenApply to double the value returned by the original future.
        CompletableFuture<Integer> transformed = completableFuture.thenApply(n -> n * 2);

        // Use thenCombine to add the results of two independent futures.
        CompletableFuture<Integer> combined = completableFuture.thenCombine(
                CompletableFuture.supplyAsync(() -> 5),
                Integer::sum
            );

        // Use thenCompose to start a second asynchronous task with the first task's result.
        CompletableFuture<Integer> composed = completableFuture.thenCompose(n ->
                CompletableFuture.supplyAsync(() -> n * 3));

        System.out.println("thenApply: " + transformed.join());
        System.out.println("thenCombine: " + combined.join());
        System.out.println("thenCompose: " + composed.join());
    }
}
