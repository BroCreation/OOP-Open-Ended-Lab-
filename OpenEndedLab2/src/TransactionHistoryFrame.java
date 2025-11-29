import javax.swing.*;
import java.awt.*;

public class TransactionHistoryFrame extends JFrame {
    public TransactionHistoryFrame(BankAccount account) {
        setTitle("Transaction History - " + account.getAccountNumber());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        initializeComponents(account);
    }

    private void initializeComponents(BankAccount account) {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Title
        JLabel titleLabel = new JLabel(
                "Transaction History for Account: " + account.getAccountNumber(),
                JLabel.CENTER
        );
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Transaction list
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (Transaction transaction : account.getTransactionHistory()) {
            listModel.addElement(transaction.toString());
        }

        JList<String> transactionList = new JList<>(listModel);
        transactionList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(transactionList);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Summary
        JLabel summaryLabel = new JLabel(
                String.format("Total Transactions: %d", account.getTransactionHistory().size()),
                JLabel.CENTER
        );
        mainPanel.add(summaryLabel, BorderLayout.SOUTH);

        add(mainPanel);
    }
}