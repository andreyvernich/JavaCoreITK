public class Main {
    public static void main(String[] args) {
        BlockingQueue<Runnable> taskQueue = new BlockingQueue<>(10);

        Thread producer = new Thread(() -> {
            for (int i = 0; i < 20; i++) {
                final int taskId = i;
                try {
                    taskQueue.enqueue(() -> {
                        System.out.println("Task " + taskId +
                                " in thread " + Thread.currentThread().getName());
                    });
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });

        Thread consumer = new Thread(() -> {
            while (true) {
                try {
                    Runnable task = taskQueue.dequeue();
                    task.run();
                    System.out.println("Task " + task + " complete");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });

        producer.start();
        consumer.start();
    }
}
