import java.time.LocalDateTime;
import java.util.concurrent.*;

public class CustomThreadPoolExecutorDemo {

    public static void main(String[] args) {

        System.out.println("=== High Traffic System Simulation ===\n");

        // Custom ThreadPoolExecutor Configuration
        int corePoolSize = 2;
        int maxPoolSize = 5;
        int queueCapacity = 10;
        long keepAliveTime = 5L;

        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                keepAliveTime,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(queueCapacity),
                new ThreadPoolExecutor.CallerRunsPolicy() // Rejection policy
        );

        // Submit 30 tasks
        for (int i = 1; i <= 30; i++) {
            final int taskId = i;

            executor.submit(() -> {
                String threadName = Thread.currentThread().getName();

                System.out.println("🚀 Task " + taskId +
                        " started by " + threadName +
                        " | Time: " + LocalDateTime.now());

                try {
                    Thread.sleep(3000); // Simulate heavy work
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                System.out.println("✅ Task " + taskId +
                        " completed by " + threadName);
            });

            System.out.println("Submitted Task " + taskId +
                    " | Active Threads: " + executor.getActiveCount() +
                    " | Queue Size: " + executor.getQueue().size());
        }

        executor.shutdown();
    }
}
