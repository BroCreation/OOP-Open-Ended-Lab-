import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// Abstract Bank Account class
abstract class BankAccount implements Serializable {
    protected String accountNumber;
    protected String pin;
    protected double balance;
    protected List<Transaction> transactionHistory;

    public BankAccount(String accountNumber, String pin, double balance) {
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
        this.transactionHistory = new ArrayList<>();
    }

    public boolean validatePin(String inputPin) {
        return this.pin.equals(inputPin);
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            transactionHistory.add(new Transaction("WITHDRAW", amount, "Self"));
            return true;
        }
        return false;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            transactionHistory.add(new Transaction("DEPOSIT", amount, "Self"));
        }
    }

    public boolean transfer(BankAccount toAccount, double amount) {
        if (withdraw(amount)) {
            toAccount.deposit(amount);
            transactionHistory.add(new Transaction("TRANSFER_OUT", amount, toAccount.getAccountNumber()));
            toAccount.transactionHistory.add(new Transaction("TRANSFER_IN", amount, this.accountNumber));
            return true;
        }
        return false;
    }

    // Getters
    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public List<Transaction> getTransactionHistory() { return transactionHistory; }

    public void addTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
    }
}

// Savings Account
class SavingsAccount extends BankAccount {
    private static final double INTEREST_RATE = 0.02;

    public SavingsAccount(String accountNumber, String pin, double balance) {
        super(accountNumber, pin, balance);
    }

    public void applyInterest() {
        double interest = balance * INTEREST_RATE;
        balance += interest;
        transactionHistory.add(new Transaction("INTEREST", interest, "System"));
    }
}

// Checking Account
class CheckingAccount extends BankAccount {
    private static final double INTEREST_RATE = 0.01;

    public CheckingAccount(String accountNumber, String pin, double balance) {
        super(accountNumber, pin, balance);
    }

    public void applyMonthlyInterest() {
        double interest = balance * INTEREST_RATE;
        balance += interest;
        transactionHistory.add(new Transaction("INTEREST", interest, "System"));
    }
}

// Transaction class
class Transaction implements Serializable {
    private String type;
    private double amount;
    private String targetAccount;
    private String timestamp;

    public Transaction(String type, double amount, String targetAccount) {
        this.type = type;
        this.amount = amount;
        this.targetAccount = targetAccount;
        this.timestamp = java.time.LocalDateTime.now().toString();
    }

    // Getters
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getTargetAccount() { return targetAccount; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("%s: $%.2f to %s at %s", type, amount, targetAccount, timestamp);
    }
}