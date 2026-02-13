import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ATMSimulation {

    // ---------------- Bank Account ----------------
    static class BankAccount {
        private double balance;

        public BankAccount(double balance) {
            this.balance = balance;
        }

        // Synchronized deposit
        public synchronized void deposit(String user, double amount) {
            System.out.println(user + " depositing ₹" + amount +
                    " | Time: " + LocalDateTime.now());

            balance += amount;

            System.out.println("✅ " + user +
                    " Deposit Successful | New Balance: ₹" + balance);
        }

        // Synchronized withdraw
        public synchronized void withdraw(String user, double amount) {
            System.out.println(user + " attempting withdrawal ₹" + amount +
                    " | Time: " + LocalDateTime.now());

            if (balance >= amount) {
                balance -= amount;

                System.out.println("💸 " + user +
                        " Withdrawal Successful | Remaining Balance: ₹" + balance);
            } else {
                System.out.println("❌ " + user +
                        " Insufficient Balance | Current Balance: ₹" + balance);
            }
        }

        public synchronized double getBalance() {
            return balance;
        }
    }

    // ---------------- ATM Task ----------------
    static class ATMUser implements Runnable {

        private String userName;
        private BankAccount account;

        public ATMUser(String userName, BankAccount account) {
            this.userName = userName;
            this.account = account;
        }

        @Override
        public void run() {
            try {
                account.withdraw(userName, 500);
                Thread.sleep(1000);
                account.deposit(userName, 200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // ---------------- Main ----------------
    public static void main(String[] args) {

        System.out.println("=== ATM Simulation Started ===\n");

        BankAccount sharedAccount = new BankAccount(2000);

        // Fixed thread pool with 5 users
        ExecutorService executor = Executors.newFixedThreadPool(5);

        for (int i = 1; i <= 5; i++) {
            executor.submit(new ATMUser("User-" + i, sharedAccount));
        }

        executor.shutdown();

        System.out.println("\n🏁 All ATM requests submitted.");
    }
}
