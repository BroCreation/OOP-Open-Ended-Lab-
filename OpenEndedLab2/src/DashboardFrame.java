import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DashboardFrame extends JFrame {
    private JLabel welcomeLabel;
    private JLabel balanceLabel;
    private JComboBox<String> accountCombo;

    public DashboardFrame() {
        setTitle("Banking App - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        initializeComponents();
        updateAccountInfo();
    }

    private void initializeComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());

        Customer customer = BankingApp.getCurrentCustomer();
        welcomeLabel = new JLabel("Welcome, " + customer.getName() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(220, 53, 69));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> {
            BankingApp.logout();
            new LoginFrame().setVisible(true);
            dispose();
        });
        headerPanel.add(logoutButton, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Account Selection Panel
        JPanel accountPanel = new JPanel(new FlowLayout());
        accountPanel.add(new JLabel("Select Account:"));

        accountCombo = new JComboBox<>();
        for (BankAccount account : customer.getAccounts()) {
            String type = account instanceof SavingsAccount ? "Savings" : "Checking";
            accountCombo.addItem(account.getAccountNumber() + " (" + type + ")");
        }
        accountCombo.addActionListener(e -> updateAccountInfo());
        accountPanel.add(accountCombo);

        mainPanel.add(accountPanel, BorderLayout.CENTER);

        // Balance Panel
        JPanel balancePanel = new JPanel();
        balancePanel.setLayout(new BoxLayout(balancePanel, BoxLayout.Y_AXIS));
        balancePanel.setBorder(BorderFactory.createTitledBorder("Account Information"));

        balanceLabel = new JLabel();
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 24));
        balanceLabel.setForeground(new Color(0, 100, 0));
        balanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        balancePanel.add(Box.createVerticalStrut(20));
        balancePanel.add(balanceLabel);
        balancePanel.add(Box.createVerticalStrut(20));

        mainPanel.add(balancePanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        JButton sendMoneyButton = new JButton("Send Money");
        sendMoneyButton.setBackground(new Color(70, 130, 180));
        sendMoneyButton.setForeground(Color.WHITE);
        sendMoneyButton.setFocusPainted(false);
        sendMoneyButton.addActionListener(e -> {
            new SendMoneyFrame().setVisible(true);
        });

        JButton depositButton = new JButton("Deposit");
        depositButton.setBackground(new Color(34, 139, 34));
        depositButton.setForeground(Color.WHITE);
        depositButton.setFocusPainted(false);
        depositButton.addActionListener(e -> {
            performDeposit();
        });

        JButton withdrawButton = new JButton("Withdraw");
        withdrawButton.setBackground(new Color(255, 140, 0));
        withdrawButton.setForeground(Color.WHITE);
        withdrawButton.setFocusPainted(false);
        withdrawButton.addActionListener(e -> {
            performWithdrawal();
        });

        JButton historyButton = new JButton("Transaction History");
        historyButton.setBackground(new Color(128, 0, 128));
        historyButton.setForeground(Color.WHITE);
        historyButton.setFocusPainted(false);
        historyButton.addActionListener(e -> {
            showTransactionHistory();
        });

        buttonPanel.add(sendMoneyButton);
        buttonPanel.add(depositButton);
        buttonPanel.add(withdrawButton);
        buttonPanel.add(historyButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void updateAccountInfo() {
        Customer customer = BankingApp.getCurrentCustomer();
        if (customer != null && accountCombo.getSelectedIndex() >= 0) {
            BankAccount selectedAccount = customer.getAccounts().get(accountCombo.getSelectedIndex());
            balanceLabel.setText(String.format("Balance: $%.2f", selectedAccount.getBalance()));
        }
    }

    private BankAccount getSelectedAccount() {
        Customer customer = BankingApp.getCurrentCustomer();
        if (customer != null && accountCombo.getSelectedIndex() >= 0) {
            return customer.getAccounts().get(accountCombo.getSelectedIndex());
        }
        return null;
    }

    private void performDeposit() {
        String amountStr = JOptionPane.showInputDialog(this, "Enter deposit amount:");
        if (amountStr != null) {
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount > 0) {
                    BankAccount account = getSelectedAccount();
                    account.deposit(amount);
                    updateAccountInfo();
                    JOptionPane.showMessageDialog(this,
                            String.format("Deposited $%.2f successfully!", amount),
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Amount must be positive", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid amount format", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void performWithdrawal() {
        String amountStr = JOptionPane.showInputDialog(this, "Enter withdrawal amount:");
        if (amountStr != null) {
            try {
                double amount = Double.parseDouble(amountStr);
                BankAccount account = getSelectedAccount();
                if (amount > 0 && account.withdraw(amount)) {
                    updateAccountInfo();
                    JOptionPane.showMessageDialog(this,
                            String.format("Withdrew $%.2f successfully!", amount),
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Invalid amount or insufficient funds", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid amount format", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showTransactionHistory() {
        BankAccount account = getSelectedAccount();
        if (account != null) {
            new TransactionHistoryFrame(account).setVisible(true);
        }
    }
}