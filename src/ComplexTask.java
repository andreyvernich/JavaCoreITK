import java.util.List;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

public class ComplexTask implements Runnable {
    private final int taskId;
    private final CyclicBarrier barrier;
    private final List<Integer> results;
    private int result;

    public ComplexTask(int taskId, CyclicBarrier barrier, List<Integer> results) {
        this.taskId = taskId;
        this.barrier = barrier;
        this.results = results;
    }

    @Override
    public void run() {
        try {
            System.out.println(Thread.currentThread().getName() +
                    " start task " + taskId);

            execute();

            System.out.println(Thread.currentThread().getName() +
                    " complete " + taskId + " . Result: " + result);

            synchronized (results) {
                results.add(result);
            }

            barrier.await();

        } catch (InterruptedException | BrokenBarrierException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void execute() {
        try {
            Thread.sleep((long) (Math.random() * 1000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        result = taskId * 10 + (int) (Math.random() * 100);
    }
}
