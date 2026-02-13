import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DeadlockPreventionSystem {

    // ---------------- Account ----------------
    static class Account {
        private final int id;
        private double balance;

        public Account(int id, double balance) {
            this.id = id;
            this.balance = balance;
        }

        public int getId() {
            return id;
        }

        public void debit(double amount) {
            balance -= amount;
        }

        public double getBalance() {
            return balance;
        }
    }

    // ---------------- Inventory ----------------
    static class Inventory {
        private final int productId;
        private int stock;

        public Inventory(int productId, int stock) {
            this.productId = productId;
            this.stock = stock;
        }

        public int getProductId() {
            return productId;
        }

        public void reduceStock() {
            stock--;
        }

        public int getStock() {
            return stock;
        }
    }

    
    public static void processOrder(Account account, Inventory inventory) {

        

        Object firstLock;
        Object secondLock;

        
        if (account.getId() < inventory.getProductId()) {
            firstLock = account;
            secondLock = inventory;
        } else {
            firstLock = inventory;
            secondLock = account;
        }

        synchronized (firstLock) {
            System.out.println(Thread.currentThread().getName()
                    + " acquired first lock");

            synchronized (secondLock) {
                System.out.println(Thread.currentThread().getName()
                        + " acquired second lock");

                
                account.debit(100);
                inventory.reduceStock();

                System.out.println(Thread.currentThread().getName()
                        + " Order Processed ✅ | Remaining Balance: "
                        + account.getBalance()
                        + " | Remaining Stock: "
                        + inventory.getStock());
            }
        }
    }

    
    public static void main(String[] args) {

        System.out.println("=== Deadlock Prevention Demo ===\n");

        Account account = new Account(1, 1000);
        Inventory inventory = new Inventory(2, 5);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        // Two concurrent tasks trying to process order
        executor.submit(() -> processOrder(account, inventory));
        executor.submit(() -> processOrder(account, inventory));

        executor.shutdown();
    }
}
