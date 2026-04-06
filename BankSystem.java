import java.util.*;

// Transaction Class
class Transaction {
    private String type;
    private double amount;
    private double balance;
    private String details;

    public Transaction(String type, double amount, double balance, String details) {
        this.type = type;
        this.amount = amount;
        this.balance = balance;
        this.details = details;
    }

    public String toString() {
        return type + " | ₹" + amount + " | Balance: ₹" + balance + " | " + details;
    }
}

// Account Class
class Account {
    private String accountNumber;
    private String name;
    private double balance;
    private ArrayList<Transaction> history;

    private static final double MIN_BALANCE = 1000;

    public Account(String accountNumber, String name, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.balance = initialDeposit;
        this.history = new ArrayList<>();

        history.add(new Transaction("Account Opened", initialDeposit, balance, "Initial Deposit"));
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public ArrayList<Transaction> getHistory() {
        return history;
    }

    // Deposit (Self)
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount!");
            return;
        }
        balance += amount;
        history.add(new Transaction("Deposit", amount, balance, "Self Deposit"));
        System.out.println("Deposit Successful!");
    }

    // Withdraw (Self)
    public void withdraw(double amount) throws Exception {
        if (amount <= 0) {
            throw new Exception("Invalid amount!");
        }

        if (amount > balance) {
            throw new Exception("Insufficient Balance!");
        }

        if ((balance - amount) < MIN_BALANCE) {
            throw new Exception("Minimum balance ₹" + MIN_BALANCE + " must be maintained!");
        }

        balance -= amount;
        history.add(new Transaction("Withdraw", amount, balance, "ATM Withdraw"));
        System.out.println("Withdrawal Successful!");
    }

    // 🔥 Transfer Debit (NO PRINT)
    public void debitForTransfer(double amount, String toAccount) {
        balance -= amount;
        history.add(new Transaction(
                "Transfer Sent",
                amount,
                balance,
                "To: " + toAccount
        ));
    }

    // 🔥 Transfer Credit (NO PRINT)
    public void creditForTransfer(double amount, String fromAccount) {
        balance += amount;
        history.add(new Transaction(
                "Transfer Received",
                amount,
                balance,
                "From: " + fromAccount
        ));
    }

    public void showBalance() {
        System.out.println("Current Balance: ₹" + balance);
    }

    public void showHistory() {
        if (history.isEmpty()) {
            System.out.println("No Transactions!");
            return;
        }
        for (Transaction t : history) {
            System.out.println(t);
        }
    }
}

// Main System
public class BankSystem {

    static HashMap<String, Account> accounts = new HashMap<>();
    static Scanner sc = new Scanner(System.in);
    static int runningNumber = 1;

    // Generate Account Number
    static String generateAccountNumber() {
        String bankCode = "1234";
        String year = "2026";
        String serial = String.format("%04d", runningNumber++);
        return bankCode + year + serial;
    }

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n===== BANK SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    createAccount();
                    break;
                case 2:
                    login();
                    break;
                case 3:
                    System.out.println("Thank You!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // Create Account
    static void createAccount() {
        sc.nextLine();

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Initial Deposit (Min ₹1000): ");
        double deposit = sc.nextDouble();

        if (deposit < 1000) {
            System.out.println("Minimum ₹1000 required!");
            return;
        }

        String accNo = generateAccountNumber();

        Account acc = new Account(accNo, name, deposit);
        accounts.put(accNo, acc);

        System.out.println("Account Created Successfully!");
        System.out.println("Your Account Number: " + accNo);
    }

    // Login
    static void login() {
        System.out.print("Enter Account Number: ");
        String accNo = sc.next();

        Account acc = accounts.get(accNo);

        if (acc == null) {
            System.out.println("Invalid Account!");
            return;
        }

        while (true) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Balance");
            System.out.println("4. Transaction History");
            System.out.println("5. Transfer Money");
            System.out.println("6. Logout");

            int ch = sc.nextInt();

            try {
                switch (ch) {
                    case 1:
                        System.out.print("Enter Amount: ");
                        acc.deposit(sc.nextDouble());
                        break;

                    case 2:
                        System.out.print("Enter Amount: ");
                        acc.withdraw(sc.nextDouble());
                        break;

                    case 3:
                        acc.showBalance();
                        break;

                    case 4:
                        acc.showHistory();
                        break;

                    case 5:
                        transfer(acc);
                        break;

                    case 6:
                        return;

                    default:
                        System.out.println("Invalid option!");
                }
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // ✅ FINAL TRANSFER (CLEAN)
    static void transfer(Account sender) {
        System.out.print("Enter Receiver Account Number: ");
        String receiverAccNo = sc.next();

        Account receiver = accounts.get(receiverAccNo);

        if (receiver == null) {
            System.out.println("Receiver account not found!");
            return;
        }

        System.out.print("Enter Amount: ");
        double amount = sc.nextDouble();

        try {
            if (amount <= 0) {
                throw new Exception("Invalid amount!");
            }

            if (amount > sender.getBalance()) {
                throw new Exception("Insufficient Balance!");
            }

            if ((sender.getBalance() - amount) < 1000) {
                throw new Exception("Minimum balance ₹1000 must be maintained!");
            }

            // ✅ No extra prints now
            sender.debitForTransfer(amount, receiverAccNo);
            receiver.creditForTransfer(amount, sender.getAccountNumber());

            System.out.println("Transfer Successful!");

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}