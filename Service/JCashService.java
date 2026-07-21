package jcash.service;

import jcash.database.UserDAO;
import jcash.model.Transaction;
import jcash.model.User;

import java.sql.SQLException;
import java.util.List;

public class JCashService extends BankingService implements Transactable {
    private UserDAO userDAO = new UserDAO();

    @Override
    public User login(String mobileNumber, String pin) {
        try {
            User user = userDAO.findByMobile(mobileNumber);
            if (user != null && user.getPin().equals(pin)) {
                return user;
            }
        } catch (SQLException e) {
            System.err.println("  Login error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public double checkBalance(User user) {
        return user.getBalance();
    }

    @Override
    public void cashIn(User user, double amount) {
        try {
            user.setBalance(user.getBalance() + amount);
            userDAO.updateBalance(user);

            Transaction tx = new Transaction(user.getUserId(), "Cash-In", amount,
                    "Cash-in of PHP " + String.format("%.2f", amount));
            userDAO.addTransaction(tx);
            user.addTransaction(tx);
        } catch (SQLException e) {
            System.err.println("  Cash-in error: " + e.getMessage());
        }
    }

    @Override
    public void transfer(User sender, String receiverMobile, double amount) {
        try {
            User receiver = userDAO.findByMobile(receiverMobile);
            if (receiver == null) {
                System.out.println("  Receiver not found.");
                return;
            }

            if (amount <= 0) {
                System.out.println("  Transfer amount must be greater than zero.");
                return;
            }

            if (sender.getBalance() < amount) {
                System.out.println("  Insufficient balance.");
                return;
            }

            sender.setBalance(sender.getBalance() - amount);
            receiver.setBalance(receiver.getBalance() + amount);

            userDAO.updateBalance(sender);
            userDAO.updateBalance(receiver);

            Transaction senderTx = new Transaction(sender.getUserId(), "Transfer-Out", amount,
                    "Transfer to " + receiver.getMobileNumber() + " (" + receiver.getFullName() + ")");
            Transaction receiverTx = new Transaction(receiver.getUserId(), "Transfer-In", amount,
                    "Transfer from " + sender.getMobileNumber() + " (" + sender.getFullName() + ")");

            userDAO.addTransaction(senderTx);
            userDAO.addTransaction(receiverTx);
            sender.addTransaction(senderTx);

            System.out.printf("  Transfer successful! New Balance: PHP %.2f%n", sender.getBalance());
        } catch (SQLException e) {
            System.err.println("  Transfer error: " + e.getMessage());
        }
    }

    @Override
    public void showTransactionLogs(User user) {
        try {
            List<Transaction> logs = userDAO.getTransactions(user.getUserId());
            if (logs.isEmpty()) {
                System.out.println("  No transaction records found.");
                return;
            }
            logs.forEach((tx) -> {
                System.out.println("  Type      : " + tx.getType());
                System.out.printf("  Amount    : PHP %.2f%n", tx.getAmount());
                System.out.println("  Details   : " + tx.getDetails());
                System.out.println("  Date/Time : " + tx.getDateTime());
                System.out.println("  " + "-".repeat(40));
            });
        } catch (SQLException e) {
            System.err.println("  Error loading transaction logs: " + e.getMessage());
        }
    }
}
