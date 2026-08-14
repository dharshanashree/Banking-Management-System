package ui;

import dao.CustomerDAO;
import model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class CustomerFormFrame extends JFrame {

    private JTextField nameField, addressField, phoneField, emailField, dobField, searchField;
    private JTable table;
    private DefaultTableModel tableModel;
    private CustomerDAO customerDAO = new CustomerDAO();
    private int selectedCustomerId = -1; // -1 means no row selected

    public CustomerFormFrame() {
        setTitle("Manage Customers");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ---- FORM PANEL (top) ----
        JPanel formPanel = new JPanel(new GridLayout(2, 5, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Customer Details"));

        nameField = new JTextField();
        addressField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        dobField = new JTextField(); // format: yyyy-MM-dd

        formPanel.add(new JLabel("Name:"));
        formPanel.add(new JLabel("Address:"));
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(new JLabel("Email:"));
        formPanel.add(new JLabel("DOB (yyyy-MM-dd):"));

        formPanel.add(nameField);
        formPanel.add(addressField);
        formPanel.add(phoneField);
        formPanel.add(emailField);
        formPanel.add(dobField);

        // ---- BUTTON PANEL ----
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);

        // ---- SEARCH PANEL ----
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchField = new JTextField(15);
        JButton searchBtn = new JButton("Search by Name");
        JButton refreshBtn = new JButton("Refresh / Show All");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(refreshBtn);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // ---- TABLE (center) ----
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Address", "Phone", "Email", "DOB"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        loadTableData(customerDAO.getAllCustomers());

        // ---- BUTTON ACTIONS ----
        addBtn.addActionListener(e -> addCustomer());
        updateBtn.addActionListener(e -> updateCustomer());
        deleteBtn.addActionListener(e -> deleteCustomer());
        clearBtn.addActionListener(e -> clearForm());
        searchBtn.addActionListener(e -> searchCustomer());
        refreshBtn.addActionListener(e -> {
            loadTableData(customerDAO.getAllCustomers());
            clearForm();
        });

        // ---- TABLE ROW CLICK -> FILL FORM ----
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedCustomerId = (int) tableModel.getValueAt(row, 0);
                nameField.setText(tableModel.getValueAt(row, 1).toString());
                addressField.setText(tableModel.getValueAt(row, 2).toString());
                phoneField.setText(tableModel.getValueAt(row, 3).toString());
                emailField.setText(tableModel.getValueAt(row, 4).toString());
                dobField.setText(tableModel.getValueAt(row, 5).toString());
            }
        });
    }

    private void loadTableData(List<Customer> customers) {
        tableModel.setRowCount(0); // clear existing rows
        for (Customer c : customers) {
            tableModel.addRow(new Object[]{
                    c.getCustomerId(), c.getName(), c.getAddress(),
                    c.getPhone(), c.getEmail(), c.getDob()
            });
        }
    }

    private boolean validateFields() {
        if (nameField.getText().trim().isEmpty() || phoneField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Phone are required.");
            return false;
        }
        try {
            LocalDate.parse(dobField.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DOB must be in yyyy-MM-dd format.");
            return false;
        }
        return true;
    }

    private void addCustomer() {
        if (!validateFields()) return;

        Customer c = new Customer();
        c.setName(nameField.getText().trim());
        c.setAddress(addressField.getText().trim());
        c.setPhone(phoneField.getText().trim());
        c.setEmail(emailField.getText().trim());
        c.setDob(LocalDate.parse(dobField.getText().trim()));

        boolean success = customerDAO.addCustomer(c);
        if (success) {
            JOptionPane.showMessageDialog(this, "Customer added successfully.");
            loadTableData(customerDAO.getAllCustomers());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add customer.");
        }
    }

    private void updateCustomer() {
        if (selectedCustomerId == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer from the table first.");
            return;
        }
        if (!validateFields()) return;

        Customer c = new Customer();
        c.setCustomerId(selectedCustomerId);
        c.setName(nameField.getText().trim());
        c.setAddress(addressField.getText().trim());
        c.setPhone(phoneField.getText().trim());
        c.setEmail(emailField.getText().trim());
        c.setDob(LocalDate.parse(dobField.getText().trim()));

        boolean success = customerDAO.updateCustomer(c);
        if (success) {
            JOptionPane.showMessageDialog(this, "Customer updated successfully.");
            loadTableData(customerDAO.getAllCustomers());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update customer.");
        }
    }

    private void deleteCustomer() {
        if (selectedCustomerId == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this customer?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = customerDAO.deleteCustomer(selectedCustomerId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Customer deleted.");
                loadTableData(customerDAO.getAllCustomers());
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete. (Check if account exists for this customer)");
            }
        }
    }

    private void searchCustomer() {
        String name = searchField.getText().trim();
        if (name.isEmpty()) {
            loadTableData(customerDAO.getAllCustomers());
        } else {
            loadTableData(customerDAO.searchByName(name));
        }
    }

    private void clearForm() {
        nameField.setText("");
        addressField.setText("");
        phoneField.setText("");
        emailField.setText("");
        dobField.setText("");
        selectedCustomerId = -1;
        table.clearSelection();
    }
}