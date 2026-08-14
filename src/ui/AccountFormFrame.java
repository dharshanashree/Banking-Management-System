package ui;

import dao.AccountDAO;
import dao.CustomerDAO;
import model.Account;
import model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class AccountFormFrame extends JFrame {

    private JTextField accountNumberField, customerIdField, balanceField;
    private JComboBox<String> accountTypeCombo;
    private JTable table;
    private DefaultTableModel tableModel;
    private AccountDAO accountDAO = new AccountDAO();
    private CustomerDAO customerDAO = new CustomerDAO();

    public AccountFormFrame() {
        setTitle("Manage Accounts");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ---- FORM PANEL ----
        JPanel formPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Open New Account"));

        accountNumberField = new JTextField();
        customerIdField = new JTextField();
        accountTypeCombo = new JComboBox<>(new String[]{"SAVINGS", "CURRENT"});
        balanceField = new JTextField();

        formPanel.add(new JLabel("Account Number:"));
        formPanel.add(new JLabel("Customer ID:"));
        formPanel.add(new JLabel("Account Type:"));
        formPanel.add(new JLabel("Opening Balance:"));

        formPanel.add(accountNumberField);
        formPanel.add(customerIdField);
        formPanel.add(accountTypeCombo);
        formPanel.add(balanceField);

        // ---- BUTTON PANEL ----
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton openBtn = new JButton("Open Account");
        JButton deleteBtn = new JButton("Delete Account");
        JButton clearBtn = new JButton("Clear");
        JButton refreshBtn = new JButton("Refresh");
        JButton viewCustomersBtn = new JButton("View Customer IDs");

        buttonPanel.add(openBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(viewCustomersBtn);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // ---- TABLE ----
        tableModel = new DefaultTableModel(
                new String[]{"Account ID", "Account Number", "Customer ID", "Type", "Balance"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        loadTableData(accountDAO.getAllAccounts());

        // ---- ACTIONS ----
        openBtn.addActionListener(e -> openAccount());
        deleteBtn.addActionListener(e -> deleteAccount());
        clearBtn.addActionListener(e -> clearForm());
        refreshBtn.addActionListener(e -> loadTableData(accountDAO.getAllAccounts()));
        viewCustomersBtn.addActionListener(e -> showCustomerIds());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                accountNumberField.setText(tableModel.getValueAt(row, 1).toString());
                customerIdField.setText(tableModel.getValueAt(row, 2).toString());
                accountTypeCombo.setSelectedItem(tableModel.getValueAt(row, 3).toString());
                balanceField.setText(tableModel.getValueAt(row, 4).toString());
            }
        });
    }

    private void loadTableData(List<Account> accounts) {
        tableModel.setRowCount(0);
        for (Account a : accounts) {
            tableModel.addRow(new Object[]{
                    a.getAccountId(), a.getAccountNumber(), a.getCustomerId(),
                    a.getAccountType(), a.getBalance()
            });
        }
    }

    private void openAccount() {
        String accNumber = accountNumberField.getText().trim();
        String custIdText = customerIdField.getText().trim();
        String balanceText = balanceField.getText().trim();

        if (accNumber.isEmpty() || custIdText.isEmpty() || balanceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }

        int customerId;
        BigDecimal balance;
        try {
            customerId = Integer.parseInt(custIdText);
            balance = new BigDecimal(balanceText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Customer ID must be a number, Balance must be a valid amount.");
            return;
        }

        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            JOptionPane.showMessageDialog(this, "Opening balance cannot be negative.");
            return;
        }

        Account acc = new Account();
        acc.setAccountNumber(accNumber);
        acc.setCustomerId(customerId);
        acc.setAccountType((String) accountTypeCombo.getSelectedItem());
        acc.setBalance(balance);

        boolean success = accountDAO.openAccount(acc);
        if (success) {
            JOptionPane.showMessageDialog(this, "Account opened successfully.");
            loadTableData(accountDAO.getAllAccounts());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to open account. Check if Customer ID exists and Account Number is unique.");
        }
    }

    private void deleteAccount() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an account from the table first.");
            return;
        }
        int accountId = (int) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Delete this account?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = accountDAO.deleteAccount(accountId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Account deleted.");
                loadTableData(accountDAO.getAllAccounts());
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete. (Check if transactions exist for this account)");
            }
        }
    }

    private void showCustomerIds() {
        List<Customer> customers = customerDAO.getAllCustomers();
        StringBuilder sb = new StringBuilder("Available Customer IDs:\n\n");
        for (Customer c : customers) {
            sb.append(c.getCustomerId()).append(" - ").append(c.getName()).append("\n");
        }
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(300, 200));
        JOptionPane.showMessageDialog(this, scroll, "Customer List", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearForm() {
        accountNumberField.setText("");
        customerIdField.setText("");
        accountTypeCombo.setSelectedIndex(0);
        balanceField.setText("");
        table.clearSelection();
    }
}