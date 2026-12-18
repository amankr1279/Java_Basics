package practice;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelReportGeneration {
    // submit tasks to different futures and then combine the result

    public String getUserData() throws InterruptedException {
        Thread.sleep(3000);
        return "Adam Smith";
    }

    public String getOrders() throws InterruptedException {
        Thread.sleep(4000);
        return "1 pizza, 2 burgers, 1 diet coke";
    }

    public String getPayments() throws InterruptedException {
        Thread.sleep(2000);
        return "Paid 100, Paid 206, Paid 10";
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        ParallelReportGeneration reportGeneration = new ParallelReportGeneration();
        ExecutorService executorService = Executors.newFixedThreadPool(3);
        ExecutorCompletionService<String> executorCompletionService = new ExecutorCompletionService<>(executorService);
        List<Future<String>> futures = new ArrayList<>();

        futures.add(executorCompletionService.submit(reportGeneration::getUserData));
        futures.add(executorCompletionService.submit(reportGeneration::getOrders));
        futures.add(executorCompletionService.submit(reportGeneration::getPayments));

        executorService.shutdown();

        StringBuilder sb = new StringBuilder();
        sb.append("Report Details :-\n");

        for (int i = 0; i < 3; i++) {
            try {
                Future<String> future = executorCompletionService.take();
                sb.append(future.get()).append("\n");
            } catch (InterruptedException | ExecutionException e) {
                // if any task fails cancel report generation
                System.out.println("Some task failed so report will not be generated");
                for (Future<String> future : futures) {
                    future.cancel(true);
                }
                throw e;
            }
        }
        System.out.println(sb.toString());
    }
}
