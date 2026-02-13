
import java.time.LocalDateTime;
import java.util.concurrent.*;

public class scheduled{

    public static void main(String[] args) {

        System.out.println("=== Scheduled Cleanup Job Started ===\n");

        // Create ScheduledExecutorService
        ScheduledExecutorService scheduler =
                Executors.newScheduledThreadPool(1);

        // Cleanup Task
        Runnable cleanupTask = () -> {
            System.out.println("🧹 Cleaning temporary files at "
                    + LocalDateTime.now()
                    + " | Thread: "
                    + Thread.currentThread().getName());

            // Simulate cleanup work
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            System.out.println("✅ Cleanup completed at "
                    + LocalDateTime.now());
        };

        // Schedule task every 5 seconds
        ScheduledFuture<?> scheduledFuture =
                scheduler.scheduleAtFixedRate(
                        cleanupTask,
                        0,          // initial delay
                        5,          // period
                        TimeUnit.SECONDS
                );

        // Stop scheduler after 20 seconds
        scheduler.schedule(() -> {
            System.out.println("\n🛑 Stopping Cleanup Scheduler...");
            scheduledFuture.cancel(true);
            scheduler.shutdown();
        }, 20, TimeUnit.SECONDS);
    }
}

