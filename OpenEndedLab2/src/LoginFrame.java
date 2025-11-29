import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private JTextField accountField;
    private JPasswordField pinField;

    public LoginFrame() {
        setTitle("Banking App - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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
        JLabel titleLabel = new JLabel("Banking App Login", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Account Number
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("Account Number:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        accountField = new JTextField(15);
        mainPanel.add(accountField, gbc);

        // PIN
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("PIN:"), gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        pinField = new JPasswordField(15);
        mainPanel.add(pinField, gbc);

        // Login Button
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(70, 130, 180));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(new LoginButtonListener());
        mainPanel.add(loginButton, gbc);

        // Sign Up Button
        gbc.gridy = 4;
        JButton signUpButton = new JButton("Sign Up");
        signUpButton.setBackground(new Color(34, 139, 34));
        signUpButton.setForeground(Color.WHITE);
        signUpButton.setFocusPainted(false);
        signUpButton.addActionListener(e -> {
            new SignUpFrame().setVisible(true);
            dispose();
        });
        mainPanel.add(signUpButton, gbc);

        add(mainPanel);
    }

    private class LoginButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String accountNumber = accountField.getText().trim();
            String pin = new String(pinField.getPassword());

            if (accountNumber.isEmpty() || pin.isEmpty()) {
                JOptionPane.showMessageDialog(LoginFrame.this,
                        "Please enter both account number and PIN",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Customer customer = BankingApp.authenticateCustomer(accountNumber, pin);
            if (customer != null) {
                new DashboardFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(LoginFrame.this,
                        "Invalid account number or PIN",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}