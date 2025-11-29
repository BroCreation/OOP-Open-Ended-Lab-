import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SendMoneyFrame extends JFrame {
    private JTextField targetAccountField;
    private JLabel targetNameLabel;
    private JButton sendButton;

    public SendMoneyFrame() {
        setTitle("Send Money");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 300);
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
        JLabel titleLabel = new JLabel("Send Money to Another Account", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Target Account
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("Target Account Number:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        targetAccountField = new JTextField(15);
        mainPanel.add(targetAccountField, gbc);

        // Search Button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton searchButton = new JButton("Search Account");
        searchButton.setBackground(new Color(70, 130, 180));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.addActionListener(new SearchButtonListener());
        mainPanel.add(searchButton, gbc);

        // Target Name
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JPanel namePanel = new JPanel(new FlowLayout());
        namePanel.add(new JLabel("Account Holder:"));
        targetNameLabel = new JLabel("Not found");
        targetNameLabel.setForeground(Color.RED);
        namePanel.add(targetNameLabel);
        mainPanel.add(namePanel, gbc);

        // Send Money Button
        gbc.gridy = 4;
        sendButton = new JButton("Send Money");
        sendButton.setBackground(new Color(34, 139, 34));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.addActionListener(new SendButtonListener());
        sendButton.setEnabled(false);
        mainPanel.add(sendButton, gbc);

        add(mainPanel);
    }

    private class SearchButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String targetAccountNumber = targetAccountField.getText().trim();

            if (targetAccountNumber.isEmpty()) {
                JOptionPane.showMessageDialog(SendMoneyFrame.this,
                        "Please enter an account number", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Search for the account in all customers
            Customer targetCustomer = BankingApp.findCustomerByAccountId(targetAccountNumber);

            if (targetCustomer != null) {
                BankAccount targetAccount = targetCustomer.getAccount(targetAccountNumber);
                if (targetAccount != null) {
                    targetNameLabel.setText(targetCustomer.getName());
                    targetNameLabel.setForeground(new Color(0, 100, 0));
                    sendButton.setEnabled(true);
                    return;
                }
            }

            targetNameLabel.setText("Account not found");
            targetNameLabel.setForeground(Color.RED);
            sendButton.setEnabled(false);
        }
    }

    private class SendButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String targetAccountNumber = targetAccountField.getText().trim();
            String amountStr = JOptionPane.showInputDialog(SendMoneyFrame.this,
                    "Enter amount to send:");

            if (amountStr != null && !amountStr.trim().isEmpty()) {
                try {
                    double amount = Double.parseDouble(amountStr);

                    if (amount <= 0) {
                        JOptionPane.showMessageDialog(SendMoneyFrame.this,
                                "Amount must be positive", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    Customer currentCustomer = BankingApp.getCurrentCustomer();
                    Customer targetCustomer = BankingApp.findCustomerByAccountId(targetAccountNumber);

                    if (targetCustomer == null) {
                        JOptionPane.showMessageDialog(SendMoneyFrame.this,
                                "Target account not found", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // For simplicity, using the first account of current customer
                    BankAccount sourceAccount = currentCustomer.getAccounts().get(0);
                    BankAccount targetAccount = targetCustomer.getAccount(targetAccountNumber);

                    if (sourceAccount == targetAccount) {
                        JOptionPane.showMessageDialog(SendMoneyFrame.this,
                                "Cannot transfer to the same account", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    if (sourceAccount.transfer(targetAccount, amount)) {
                        BankingApp.saveData(); // Save after transfer
                        JOptionPane.showMessageDialog(SendMoneyFrame.this,
                                String.format("Successfully sent $%.2f to %s", amount, targetAccountNumber),
                                "Transfer Successful", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(SendMoneyFrame.this,
                                "Transfer failed. Check amount and try again.",
                                "Transfer Failed", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(SendMoneyFrame.this,
                            "Invalid amount format", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}