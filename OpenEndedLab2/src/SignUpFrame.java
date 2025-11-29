import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class SignUpFrame extends JFrame {
    private JTextField nameField;
    private JTextField customerIdField;
    private JComboBox<String> accountTypeCombo;
    private JPasswordField pinField;
    private JPasswordField confirmPinField;
    private JCheckBox generateIdCheckbox;

    public SignUpFrame() {
        setTitle("Banking App - Sign Up");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 450);
        setLocationRelativeTo(null);
        setResizable(false);

        initializeComponents();
    }

    private void initializeComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("Create New Account", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Name
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("Full Name:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        nameField = new JTextField(15);
        mainPanel.add(nameField, gbc);

        // Customer ID
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Customer ID:"), gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        JPanel idPanel = new JPanel(new BorderLayout());
        customerIdField = new JTextField(10);
        generateIdCheckbox = new JCheckBox("Generate Auto");
        generateIdCheckbox.addActionListener(e -> {
            if (generateIdCheckbox.isSelected()) {
                customerIdField.setText(generateCustomerId());
                customerIdField.setEnabled(false);
            } else {
                customerIdField.setEnabled(true);
                customerIdField.setText("");
            }
        });

        idPanel.add(customerIdField, BorderLayout.CENTER);
        idPanel.add(generateIdCheckbox, BorderLayout.EAST);
        mainPanel.add(idPanel, gbc);

        // Account Type
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Account Type:"), gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        String[] accountTypes = {"Savings", "Checking"};
        accountTypeCombo = new JComboBox<>(accountTypes);
        mainPanel.add(accountTypeCombo, gbc);

        // PIN
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("PIN (4 digits):"), gbc);

        gbc.gridx = 1; gbc.gridy = 4;
        pinField = new JPasswordField(15);
        mainPanel.add(pinField, gbc);

        // Confirm PIN
        gbc.gridx = 0; gbc.gridy = 5;
        mainPanel.add(new JLabel("Confirm PIN:"), gbc);

        gbc.gridx = 1; gbc.gridy = 5;
        confirmPinField = new JPasswordField(15);
        mainPanel.add(confirmPinField, gbc);

        // Buttons
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton createButton = new JButton("Create Account");
        createButton.setBackground(new Color(34, 139, 34));
        createButton.setForeground(Color.WHITE);
        createButton.setFocusPainted(false);
        createButton.addActionListener(new CreateAccountListener());

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(new Color(220, 53, 69));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        buttonPanel.add(createButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
    }

    private String generateCustomerId() {
        Random rand = new Random();
        String customerId;
        do {
            customerId = "C" + String.format("%03d", rand.nextInt(1000));
        } while (BankingApp.isCustomerIdExists(customerId));
        return customerId;
    }

    private String generateAccountNumber(String accountType) {
        Random rand = new Random();
        String accountNumber;
        do {
            accountNumber = accountType.substring(0, 3).toUpperCase() +
                    String.format("%03d", rand.nextInt(1000));
        } while (BankingApp.isAccountIdExists(accountNumber));
        return accountNumber;
    }

    private class CreateAccountListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String name = nameField.getText().trim();
            String customerId = customerIdField.getText().trim();
            String pin = new String(pinField.getPassword());
            String confirmPin = new String(confirmPinField.getPassword());
            String accountType = (String) accountTypeCombo.getSelectedItem();

            // Validation
            if (name.isEmpty() || customerId.isEmpty() || pin.isEmpty() || confirmPin.isEmpty()) {
                JOptionPane.showMessageDialog(SignUpFrame.this,
                        "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!pin.equals(confirmPin)) {
                JOptionPane.showMessageDialog(SignUpFrame.this,
                        "PINs do not match", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!pin.matches("\\d{4}")) {
                JOptionPane.showMessageDialog(SignUpFrame.this,
                        "PIN must be 4 digits", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!generateIdCheckbox.isSelected() && BankingApp.isCustomerIdExists(customerId)) {
                JOptionPane.showMessageDialog(SignUpFrame.this,
                        "Customer ID already exists. Please use a different ID or generate automatically.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Generate account number
            String accountNumber = generateAccountNumber(accountType);

            // Create new customer and account
            Customer customer;
            if (generateIdCheckbox.isSelected()) {
                customer = new Customer(customerId, name);
            } else {
                customer = new Customer(customerId, name);
            }

            BankAccount account;
            double initialBalance = 0.0;

            if ("Savings".equals(accountType)) {
                account = new SavingsAccount(accountNumber, pin, initialBalance);
            } else {
                account = new CheckingAccount(accountNumber, pin, initialBalance);
            }

            customer.addAccount(account);
            BankingApp.addCustomer(customer);

            JOptionPane.showMessageDialog(SignUpFrame.this,
                    "Account created successfully!\n" +
                            "Customer ID: " + customerId + "\n" +
                            "Account Number: " + accountNumber + "\n" +
                            "Account Type: " + accountType + "\n" +
                            "Initial Balance: $" + String.format("%.2f", initialBalance),
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            // Auto login after signup
            BankingApp.authenticateCustomer(accountNumber, pin);
            new DashboardFrame().setVisible(true);
            dispose();
        }
    }
}