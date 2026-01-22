import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class ComplexTaskExecutor {
    private final int numberOfThreads;

    public ComplexTaskExecutor(int numberOfThreads) {
        this.numberOfThreads = numberOfThreads;
    }

    public void executeTasks(int numberOfTasks) {
        List<Integer> results = new CopyOnWriteArrayList<>();

        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);

        CyclicBarrier barrier = new CyclicBarrier(numberOfTasks, () -> {
            combineResults(results);
        });

        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < numberOfTasks; i++) {
            ComplexTask task = new ComplexTask(i, barrier, results);
            futures.add(executorService.submit(task));
        }

        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (InterruptedException | ExecutionException e) {
                System.err.println(e.getMessage());
            }
        }

        executorService.shutdown();

        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private void combineResults(List<Integer> results) {
        System.out.println("Results: " + results);

        if (!results.isEmpty()) {
            int total = results.stream().mapToInt(Integer::intValue).sum();
            double average = results.stream().mapToInt(Integer::intValue).average().orElse(0);

            System.out.println("Total: " + total);
            System.out.println("Average: " + average);
        } else {
            System.out.println("Error!!!");
        }
    }
}
