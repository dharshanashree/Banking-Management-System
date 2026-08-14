package ui;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    public DashboardFrame() {
        setTitle("Bank Management System - Dashboard");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(6, 1, 10, 10));

        JButton customerBtn = new JButton("Manage Customers");
        JButton accountBtn = new JButton("Manage Accounts");
        JButton transactionBtn = new JButton("Deposit / Withdraw");
        JButton transferBtn = new JButton("Fund Transfer");
        JButton statementBtn = new JButton("Transaction Statement");
        JButton logoutBtn = new JButton("Logout");

        add(customerBtn);
        add(accountBtn);
        add(transactionBtn);
        add(transferBtn);
        add(statementBtn);
        add(logoutBtn);

        customerBtn.addActionListener(e -> new CustomerFormFrame().setVisible(true));
        accountBtn.addActionListener(e -> new AccountFormFrame().setVisible(true));
        transactionBtn.addActionListener(e -> new TransactionFrame().setVisible(true));
        transferBtn.addActionListener(e -> new TransferFrame().setVisible(true));
        statementBtn.addActionListener(e -> new StatementFrame().setVisible(true));

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }
}