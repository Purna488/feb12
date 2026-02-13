import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ParallelFileProcessingSystem {

    // File Processing Task
    static class FileProcessor implements Runnable {

        private String fileName;

        public FileProcessor(String fileName) {
            this.fileName = fileName;
        }

        @Override
        public void run() {
            try {
                String threadName = Thread.currentThread().getName();

                System.out.println("📂 Processing " + fileName +
                        " | Started at: " + LocalDateTime.now() +
                        " | Thread: " + threadName);

                // Simulate file processing time (3 seconds)
                Thread.sleep(3000);

                System.out.println("✅ Completed " + fileName +
                        " | Finished at: " + LocalDateTime.now() +
                        " | Thread: " + threadName);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("⚠ Processing interrupted for " + fileName);
            }
        }
    }

    public static void main(String[] args) {

        System.out.println("=== Parallel File Processing System ===\n");

        // Create thread pool with 5 threads
        ExecutorService executor = Executors.newFixedThreadPool(5);

        // Submit 5 file processing tasks
        for (int i = 1; i <= 5; i++) {
            executor.submit(new FileProcessor("File-" + i + ".txt"));
        }

        // Shutdown executor (no new tasks allowed)
        executor.shutdown();

        try {
            // Wait for all tasks to finish
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow(); // Force shutdown if not finished
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }

        System.out.println("\n🛑 All file processing tasks completed.");
    }
}
