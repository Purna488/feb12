import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ApiRequestProcessingSystem {

    static class ApiRequestTask implements Runnable {

        private int requestId;

        public ApiRequestTask(int requestId) {
            this.requestId = requestId;
        }

        @Override
        public void run() {
            try {
                String threadName = Thread.currentThread().getName();

                System.out.println("📥 Request " + requestId +
                        " received at " + LocalDateTime.now() +
                        " | Handled by: " + threadName);

                // Simulate API processing time
                Thread.sleep(2000);

                System.out.println("✅ Request " + requestId +
                        " processed by: " + threadName +
                        " at " + LocalDateTime.now());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("⚠ Request " + requestId + " interrupted");
            }
        }
    }

    public static void main(String[] args) {

        System.out.println("=== API Request Processing System ===\n");

        // Fixed thread pool with 5 threads
        ExecutorService executor = Executors.newFixedThreadPool(5);

        // Submit 20 API requests
        for (int i = 1; i <= 20; i++) {
            executor.submit(new ApiRequestTask(i));
        }

        executor.shutdown();

        try {
            if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }
}
