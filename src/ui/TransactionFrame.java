package ui;

import dao.TransactionDAO;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class TransactionFrame extends JFrame {

    private JTextField accountNumberField;
    private JTextField amountField;
    private JTextField transferAccountField;

    private JButton depositBtn;
    private JButton withdrawBtn;
    private JButton transferBtn;
    private JButton clearBtn;

    private TransactionDAO transactionDAO = new TransactionDAO();

    public TransactionFrame() {

        setTitle("Bank Transactions");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10,10));

        // ================= FORM PANEL =================

        JPanel formPanel = new JPanel(new GridLayout(3,2,10,10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Transaction Details"));

        formPanel.add(new JLabel("Account Number:"));
        accountNumberField = new JTextField();
        formPanel.add(accountNumberField);

        formPanel.add(new JLabel("Amount:"));
        amountField = new JTextField();
        formPanel.add(amountField);

        formPanel.add(new JLabel("Transfer To (Only for Transfer):"));
        transferAccountField = new JTextField();
        formPanel.add(transferAccountField);

        add(formPanel, BorderLayout.CENTER);

        // ================= BUTTON PANEL =================

        JPanel buttonPanel = new JPanel(new FlowLayout());

        depositBtn = new JButton("Deposit");
        withdrawBtn = new JButton("Withdraw");
        transferBtn = new JButton("Transfer");
        clearBtn = new JButton("Clear");

        buttonPanel.add(depositBtn);
        buttonPanel.add(withdrawBtn);
        buttonPanel.add(transferBtn);
        buttonPanel.add(clearBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        // ================= EVENTS =================

        depositBtn.addActionListener(e -> deposit());

        withdrawBtn.addActionListener(e -> withdraw());

        transferBtn.addActionListener(e -> transfer());

        clearBtn.addActionListener(e -> clearForm());
    }

    // ================= DEPOSIT =================

    private void deposit() {

        String accountNumber = accountNumberField.getText().trim();
        String amountText = amountField.getText().trim();

        if(accountNumber.isEmpty() || amountText.isEmpty()){

            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields.");

            return;
        }

        try{

            BigDecimal amount = new BigDecimal(amountText);

            if(amount.compareTo(BigDecimal.ZERO)<=0){

                JOptionPane.showMessageDialog(this,
                        "Amount must be greater than zero.");

                return;
            }

            boolean success =
                    transactionDAO.deposit(accountNumber, amount);

            if(success){

                JOptionPane.showMessageDialog(this,
                        "Amount deposited successfully.");

                clearForm();

            }else{

                JOptionPane.showMessageDialog(this,
                        "Deposit failed. Check account number.");

            }

        }catch(NumberFormatException e){

            JOptionPane.showMessageDialog(this,
                    "Invalid amount.");

        }

    }

    // ================= WITHDRAW =================

    private void withdraw(){

        String accountNumber = accountNumberField.getText().trim();
        String amountText = amountField.getText().trim();

        if(accountNumber.isEmpty() || amountText.isEmpty()){

            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields.");

            return;
        }

        try{

            BigDecimal amount = new BigDecimal(amountText);

            if(amount.compareTo(BigDecimal.ZERO)<=0){

                JOptionPane.showMessageDialog(this,
                        "Amount must be greater than zero.");

                return;
            }

            boolean success =
                    transactionDAO.withdraw(accountNumber, amount);

            if(success){

                JOptionPane.showMessageDialog(this,
                        "Withdrawal successful.");

                clearForm();

            }else{

                JOptionPane.showMessageDialog(this,
                        "Withdrawal failed.\nCheck account number or balance.");

            }

        }catch(NumberFormatException e){

            JOptionPane.showMessageDialog(this,
                    "Invalid amount.");

        }

    }

    // ================= TRANSFER =================

    private void transfer(){

        String fromAccount = accountNumberField.getText().trim();
        String toAccount = transferAccountField.getText().trim();
        String amountText = amountField.getText().trim();

        if(fromAccount.isEmpty() ||
                toAccount.isEmpty() ||
                amountText.isEmpty()){

            JOptionPane.showMessageDialog(this,
                    "Please fill all fields.");

            return;
        }

        try{

            BigDecimal amount = new BigDecimal(amountText);

            if(amount.compareTo(BigDecimal.ZERO)<=0){

                JOptionPane.showMessageDialog(this,
                        "Amount must be greater than zero.");

                return;
            }

            boolean success =
                    transactionDAO.transfer(fromAccount, toAccount, amount);

            if(success){

                JOptionPane.showMessageDialog(this,
                        "Transfer completed successfully.");

                clearForm();

            }else{

                JOptionPane.showMessageDialog(this,
                        "Transfer failed.\nCheck account numbers or balance.");

            }

        }catch(NumberFormatException e){

            JOptionPane.showMessageDialog(this,
                    "Invalid amount.");

        }

    }

    // ================= CLEAR =================

    private void clearForm(){

        accountNumberField.setText("");
        amountField.setText("");
        transferAccountField.setText("");

    }

}