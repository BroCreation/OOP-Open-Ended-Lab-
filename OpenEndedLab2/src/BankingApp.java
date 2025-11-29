import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BankingApp {
    private static List<Customer> customers = new ArrayList<>();
    private static Customer currentCustomer = null;
    private static final String DATA_FILE = "bank_data.ser";

    public static void main(String[] args) {
        // Load existing data
        loadData();

        // Create and show login frame
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }

    @SuppressWarnings("unchecked")
    private static void loadData() {
        try {
            customers = FileHandler.loadData(DATA_FILE);
            if (customers.isEmpty()) {
                // Initialize with sample data if no data exists
                initializeSampleData();
                saveData();
            }
        } catch (Exception e) {
            System.out.println("No existing data found or error loading. Starting with sample data.");
            initializeSampleData();
            saveData();
        }
    }

    public static void saveData() {
        FileHandler.saveData(DATA_FILE, customers);
    }

    private static void initializeSampleData() {
        // Create sample customers
        Customer customer1 = new Customer("C001", "John Doe");
        Customer customer2 = new Customer("C002", "Jane Smith");

        // Create sample accounts
        SavingsAccount savings1 = new SavingsAccount("SAV001", "1234", 5000.0);
        CheckingAccount checking1 = new CheckingAccount("CHK001", "1234", 3000.0);
        SavingsAccount savings2 = new SavingsAccount("SAV002", "5678", 8000.0);

        customer1.addAccount(savings1);
        customer1.addAccount(checking1);
        customer2.addAccount(savings2);

        customers.add(customer1);
        customers.add(customer2);
    }

    public static Customer authenticateCustomer(String accountId, String pin) {
        for (Customer customer : customers) {
            BankAccount account = customer.getAccount(accountId);
            if (account != null && account.validatePin(pin)) {
                currentCustomer = customer;
                return customer;
            }
        }
        return null;
    }

    public static Customer findCustomerByAccountId(String accountId) {
        for (Customer customer : customers) {
            BankAccount account = customer.getAccount(accountId);
            if (account != null) {
                return customer;
            }
        }
        return null;
    }

    public static boolean isAccountIdExists(String accountId) {
        return findCustomerByAccountId(accountId) != null;
    }

    public static boolean isCustomerIdExists(String customerId) {
        for (Customer customer : customers) {
            if (customer.getId().equals(customerId)) {
                return true;
            }
        }
        return false;
    }

    public static void addCustomer(Customer customer) {
        customers.add(customer);
        saveData();
    }

    public static Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public static void logout() {
        saveData(); // Save data on logout
        currentCustomer = null;
    }

    public static List<Customer> getAllCustomers() {
        return customers;
    }
}