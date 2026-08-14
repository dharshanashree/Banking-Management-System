package ui;

import dao.TransactionDAO;
import model.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StatementFrame extends JFrame {

    private JTextField accountIdField;
    private JTable table;
    private DefaultTableModel tableModel;

    private TransactionDAO transactionDAO = new TransactionDAO();

    public StatementFrame() {

        setTitle("Account Statement");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ===================== TOP PANEL =====================
        JPanel topPanel = new JPanel(new FlowLayout());

        topPanel.add(new JLabel("Account ID:"));

        accountIdField = new JTextField(10);
        topPanel.add(accountIdField);

        JButton viewBtn = new JButton("View Statement");
        JButton clearBtn = new JButton("Clear");

        topPanel.add(viewBtn);
        topPanel.add(clearBtn);

        add(topPanel, BorderLayout.NORTH);

        // ===================== TABLE =====================
        tableModel = new DefaultTableModel(
                new String[]{
                        "Transaction ID",
                        "Account ID",
                        "Type",
                        "Amount",
                        "Balance After",
                        "Transaction Date",
                        "Remarks"
                }, 0);

        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        // ===================== BUTTON ACTIONS =====================
        viewBtn.addActionListener(e -> loadStatement());
        clearBtn.addActionListener(e -> clearForm());
    }

    private void loadStatement() {

        String accountIdText = accountIdField.getText().trim();

        if (accountIdText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Account ID.");
            return;
        }

        int accountId;

        try {
            accountId = Integer.parseInt(accountIdText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Account ID must be numeric.");
            return;
        }

        List<Transaction> transactions =
                transactionDAO.getTransactionHistory(accountId);

        tableModel.setRowCount(0);

        if (transactions.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No transactions found for this account.");
            return;
        }

        for (Transaction t : transactions) {

            tableModel.addRow(new Object[]{
                    t.getTransactionId(),
                    t.getAccountId(),
                    t.getTransactionType(),
                    t.getAmount(),
                    t.getBalanceAfter(),
                    t.getTransactionDate(),
                    t.getRemarks()
            });
        }
    }

    private void clearForm() {

        accountIdField.setText("");
        tableModel.setRowCount(0);
        table.clearSelection();
    }
}