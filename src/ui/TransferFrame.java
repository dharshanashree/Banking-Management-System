package ui;

import dao.TransactionDAO;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class TransferFrame extends JFrame {

    private JTextField fromAccountField;
    private JTextField toAccountField;
    private JTextField amountField;

    private TransactionDAO transactionDAO = new TransactionDAO();

    public TransferFrame() {

        setTitle("Fund Transfer");
        setSize(450, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ================= FORM PANEL =================

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Transfer Details"));

        formPanel.add(new JLabel("From Account Number:"));
        fromAccountField = new JTextField();
        formPanel.add(fromAccountField);

        formPanel.add(new JLabel("To Account Number:"));
        toAccountField = new JTextField();
        formPanel.add(toAccountField);

        formPanel.add(new JLabel("Amount:"));
        amountField = new JTextField();
        formPanel.add(amountField);

        add(formPanel, BorderLayout.CENTER);

        // ================= BUTTON PANEL =================

        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton transferBtn = new JButton("Transfer");
        JButton clearBtn = new JButton("Clear");

        buttonPanel.add(transferBtn);
        buttonPanel.add(clearBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        // ================= ACTIONS =================

        transferBtn.addActionListener(e -> transferAmount());

        clearBtn.addActionListener(e -> clearForm());
    }

    private void transferAmount() {

        String fromAccount = fromAccountField.getText().trim();
        String toAccount = toAccountField.getText().trim();
        String amountText = amountField.getText().trim();

        if (fromAccount.isEmpty() || toAccount.isEmpty() || amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All fields are required.");
            return;
        }

        if (fromAccount.equals(toAccount)) {
            JOptionPane.showMessageDialog(this,
                    "Sender and Receiver accounts cannot be the same.");
            return;
        }

        BigDecimal amount;

        try {
            amount = new BigDecimal(amountText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid amount.");
            return;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Amount must be greater than zero.");
            return;
        }

        boolean success = transactionDAO.transfer(fromAccount, toAccount, amount);

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Amount transferred successfully.");
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Transfer failed.\nCheck account numbers and available balance.");
        }
    }

    private void clearForm() {
        fromAccountField.setText("");
        toAccountField.setText("");
        amountField.setText("");
    }
}