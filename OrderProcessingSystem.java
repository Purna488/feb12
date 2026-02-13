import java.time.LocalDateTime;
import java.util.concurrent.*;

public class OrderProcessingSystem {

    // Order class
    static class Order {
        private final int orderId;

        public Order(int orderId) {
            this.orderId = orderId;
        }

        public int getOrderId() {
            return orderId;
        }
    }

    public static void main(String[] args) {

        System.out.println("=== Order Queue Processing System ===\n");

        // Thread-safe BlockingQueue
        BlockingQueue<Order> orderQueue = new LinkedBlockingQueue<>();

        // Producer Thread
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 10; i++) {
                    Order order = new Order(i);
                    orderQueue.put(order); // Automatically blocks if full

                    System.out.println("🛒 Order Placed: " + order.getOrderId()
                            + " at " + LocalDateTime.now());

                    Thread.sleep(1000); // Simulate order arrival delay
                }

                // Poison pill to signal consumers to stop
                orderQueue.put(new Order(-1));

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // Consumer Executor (2 worker threads)
        ExecutorService consumerExecutor = Executors.newFixedThreadPool(2);

        Runnable consumerTask = () -> {
            try {
                while (true) {
                    Order order = orderQueue.take(); // Blocks if empty

                    // Stop signal
                    if (order.getOrderId() == -1) {
                        orderQueue.put(order); // Pass poison pill to others
                        break;
                    }

                    System.out.println("📦 Processing Order: "
                            + order.getOrderId()
                            + " | Thread: "
                            + Thread.currentThread().getName()
                            + " | Time: "
                            + LocalDateTime.now());

                    Thread.sleep(2000); // Simulate processing time

                    System.out.println("✅ Order Completed: "
                            + order.getOrderId());
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        // Start producer
        producer.start();

        // Start consumers
        consumerExecutor.submit(consumerTask);
        consumerExecutor.submit(consumerTask);

        try {
            producer.join(); // Wait for producer to finish
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        consumerExecutor.shutdown();
    }
}

