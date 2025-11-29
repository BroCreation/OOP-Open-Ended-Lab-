import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

class Customer implements Serializable {
    private String id;
    private String name;
    private List<BankAccount> accounts;

    public Customer(String id, String name) {
        this.id = id;
        this.name = name;
        this.accounts = new ArrayList<>();
    }

    public void addAccount(BankAccount account) {
        accounts.add(account);
    }

    public BankAccount getAccount(String accountNumber) {
        for (BankAccount account : accounts) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return account;
            }
        }
        return null;
    }

    public List<BankAccount> getAccounts() {
        return accounts;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
}