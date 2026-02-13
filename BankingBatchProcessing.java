import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class BankingBatchProcessing {

    // Account class
    static class BankAccount {
        private String accountNumber;
        private double balance;

        public BankAccount(String accountNumber, double balance) {
            this.accountNumber = accountNumber;
            this.balance = balance;
        }

        public String getAccountNumber() {
            return accountNumber;
        }

        public double getBalance() {
            return balance;
        }
    }

    // Interest Calculation Task
    static class InterestCalculator implements Callable<String> {

        private BankAccount account;
        private static final double INTEREST_RATE = 0.05; // 5%

        public InterestCalculator(BankAccount account) {
            this.account = account;
        }

        @Override
        public String call() throws Exception {

            String threadName = Thread.currentThread().getName();

            System.out.println("Calculating interest for Account: "
                    + account.getAccountNumber()
                    + " | Processed by: " + threadName);

            // Simulate processing delay
            Thread.sleep(2000);

            double interest = account.getBalance() * INTEREST_RATE;

            return "Account: " + account.getAccountNumber()
                    + " | Interest: ₹" + interest
                    + " | Thread: " + threadName;
        }
    }

    public static void main(String[] args) {

        System.out.println("=== Banking Batch Interest Processing ===\n");

        ExecutorService executor = Executors.newFixedThreadPool(3);

        List<BankAccount> accounts = new ArrayList<>();
        accounts.add(new BankAccount("ACC1001", 10000));
        accounts.add(new BankAccount("ACC1002", 20000));
        accounts.add(new BankAccount("ACC1003", 30000));
        accounts.add(new BankAccount("ACC1004", 40000));
        accounts.add(new BankAccount("ACC1005", 50000));

        List<Future<String>> futures = new ArrayList<>();

        // Submit tasks
        for (BankAccount account : accounts) {
            futures.add(executor.submit(new InterestCalculator(account)));
        }

        // Collect results (Blocking get)
        for (Future<String> future : futures) {
            try {
                String result = future.get(); // BLOCKING call
                System.out.println("Result: " + result);
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }

        executor.shutdown();
    }
}

