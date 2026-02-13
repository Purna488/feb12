import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class HighLoadSimulationSystem {

    private static final int TOTAL_REQUESTS = 100;
    private static final int THREAD_POOL_SIZE = 10;

    // Simulated Request Task
    static class RequestTask implements Runnable {

        private final int requestId;

        public RequestTask(int requestId) {
            this.requestId = requestId;
        }

        @Override
        public void run() {
            try {
                String threadName = Thread.currentThread().getName();

                System.out.println("Processing Request " + requestId +
                        " | Thread: " + threadName);

                // Simulate processing time (1 second)
                Thread.sleep(1000);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== High Load Simulation (100 Requests) ===\n");

        // ---------------- MULTI-THREAD EXECUTION ----------------
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        long startTime = System.currentTimeMillis();

        for (int i = 1; i <= TOTAL_REQUESTS; i++) {
            executor.submit(new RequestTask(i));
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.MINUTES);

        long endTime = System.currentTimeMillis();
        long parallelTime = endTime - startTime;

        System.out.println("\n🚀 Parallel Execution Time (10 threads): "
                + parallelTime / 1000.0 + " seconds");

        // ---------------- SINGLE THREAD EXECUTION ----------------
        long singleStart = System.currentTimeMillis();

        for (int i = 1; i <= TOTAL_REQUESTS; i++) {
            Thread.sleep(1000); // Same work simulation
        }

        long singleEnd = System.currentTimeMillis();
        long singleTime = singleEnd - singleStart;

        System.out.println("🐢 Single Thread Execution Time: "
                + singleTime / 1000.0 + " seconds");

        
        System.out.println("\n📊 Performance Improvement: "
                + (singleTime / (double) parallelTime) + "x faster");
    }
}
