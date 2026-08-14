package dao;

import db.DBConnection;
import model.Account;
import model.Transaction;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    private AccountDAO accountDAO = new AccountDAO();

    // DEPOSIT
    public boolean deposit(String accountNumber, BigDecimal amount) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                conn.rollback();
                return false; // invalid amount
            }

            Account acc = accountDAO.getAccountByNumber(accountNumber);
            if (acc == null) {
                conn.rollback();
                return false;
            }

            BigDecimal newBalance = acc.getBalance().add(amount);
            accountDAO.updateBalance(conn, acc.getAccountId(), newBalance);

            insertTransaction(conn, acc.getAccountId(), "DEPOSIT", amount, newBalance, "Cash deposit");

            conn.commit();
            return true;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // WITHDRAW
    public boolean withdraw(String accountNumber, BigDecimal amount) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                conn.rollback();
                return false; // invalid amount
            }

            Account acc = accountDAO.getAccountByNumber(accountNumber);
            if (acc == null || acc.getBalance().compareTo(amount) < 0) {
                conn.rollback();
                return false; // account not found OR insufficient balance
            }

            BigDecimal newBalance = acc.getBalance().subtract(amount);
            accountDAO.updateBalance(conn, acc.getAccountId(), newBalance);

            insertTransaction(conn, acc.getAccountId(), "WITHDRAW", amount, newBalance, "Cash withdrawal");

            conn.commit();
            return true;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // TRANSFER - the important one, shows real transaction handling
    public boolean transfer(String fromAccNumber, String toAccNumber, BigDecimal amount) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                conn.rollback();
                return false; // invalid amount
            }

            Account fromAcc = accountDAO.getAccountByNumber(fromAccNumber);
            Account toAcc = accountDAO.getAccountByNumber(toAccNumber);

            if (fromAcc == null || toAcc == null) {
                conn.rollback();
                return false;
            }
            if (fromAcc.getBalance().compareTo(amount) < 0) {
                conn.rollback();
                return false; // insufficient balance
            }

            // debit sender
            BigDecimal newFromBalance = fromAcc.getBalance().subtract(amount);
            accountDAO.updateBalance(conn, fromAcc.getAccountId(), newFromBalance);
            insertTransaction(conn, fromAcc.getAccountId(), "TRANSFER_OUT", amount, newFromBalance,
                    "Transfer to " + toAccNumber);

            // credit receiver
            BigDecimal newToBalance = toAcc.getBalance().add(amount);
            accountDAO.updateBalance(conn, toAcc.getAccountId(), newToBalance);
            insertTransaction(conn, toAcc.getAccountId(), "TRANSFER_IN", amount, newToBalance,
                    "Transfer from " + fromAccNumber);

            conn.commit(); // both updates succeed together, or neither does
            return true;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // helper - insert transaction row (used inside same connection/transaction)
    private void insertTransaction(Connection conn, int accountId, String type, BigDecimal amount,
                                   BigDecimal balanceAfter, String remarks) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after, remarks) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setBigDecimal(4, balanceAfter);
            ps.setString(5, remarks);
            ps.executeUpdate();
        }
    }

    // READ - get transaction history for an account
    public List<Transaction> getTransactionHistory(int accountId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY transaction_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, accountId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Transaction t = new Transaction();
                t.setTransactionId(rs.getInt("transaction_id"));
                t.setAccountId(rs.getInt("account_id"));
                t.setTransactionType(rs.getString("transaction_type"));
                t.setAmount(rs.getBigDecimal("amount"));
                t.setBalanceAfter(rs.getBigDecimal("balance_after"));
                t.setTransactionDate(rs.getTimestamp("transaction_date"));
                t.setRemarks(rs.getString("remarks"));
                list.add(t);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}