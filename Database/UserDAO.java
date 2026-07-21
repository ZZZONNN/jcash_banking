package jcash.database;

import jcash.model.Transaction;
import jcash.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public void setupTables() throws SQLException {
        String createUserTable =
            "CREATE TABLE IF NOT EXISTS jcash_user (" +
            "user_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
            "mobile_number VARCHAR(11) UNIQUE NOT NULL, " +
            "pin VARCHAR(10) NOT NULL, " +
            "full_name VARCHAR(100) NOT NULL, " +
            "balance DOUBLE DEFAULT 0.00)";

        String createTransactionTable =
            "CREATE TABLE IF NOT EXISTS jcash_transaction (" +
            "transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
            "user_id BIGINT NOT NULL, " +
            "type VARCHAR(20) NOT NULL, " +
            "amount DOUBLE NOT NULL, " +
            "details VARCHAR(255), " +
            "date_time DATETIME DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (user_id) REFERENCES jcash_user(user_id))";

        try (Statement st = DatabaseConnection.getConnection().createStatement()) {
            st.execute(createUserTable);
            st.execute(createTransactionTable);
        }
    }

    public void seedUsers() throws SQLException {
        String countSql = "SELECT COUNT(*) AS total FROM jcash_user";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(countSql)) {
            if (rs.next() && rs.getInt("total") == 0) {
                String insertSql =
                    "INSERT INTO jcash_user (mobile_number, pin, full_name, balance) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(insertSql)) {
                    ps.setString(1, "09123456789"); ps.setString(2, "1234");
                    ps.setString(3, "Juan Dela Cruz"); ps.setDouble(4, 5000.00);
                    ps.executeUpdate();

                    ps.setString(1, "09987654321"); ps.setString(2, "5678");
                    ps.setString(3, "Maria Santos"); ps.setDouble(4, 10000.00);
                    ps.executeUpdate();
                }
            }
        }
    }

    public boolean insertUser(User user) throws SQLException {
        String sql = "INSERT INTO jcash_user (mobile_number, pin, full_name, balance) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, user.getMobileNumber());
            ps.setString(2, user.getPin());
            ps.setString(3, user.getFullName());
            ps.setDouble(4, user.getBalance());
            return ps.executeUpdate() > 0;
        }
    }

    public User findByMobile(String mobileNumber) throws SQLException {
        String sql = "SELECT * FROM jcash_user WHERE mobile_number = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, mobileNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getLong("user_id"),
                        rs.getString("mobile_number"),
                        rs.getString("pin"),
                        rs.getString("full_name"),
                        rs.getDouble("balance")
                    );
                }
            }
        }
        return null;
    }

    public void updateBalance(User user) throws SQLException {
        String sql = "UPDATE jcash_user SET balance = ? WHERE user_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setDouble(1, user.getBalance());
            ps.setLong(2, user.getUserId());
            ps.executeUpdate();
        }
    }

    public void addTransaction(Transaction tx) throws SQLException {
        String sql = "INSERT INTO jcash_transaction (user_id, type, amount, details) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setLong(1, tx.getUserId());
            ps.setString(2, tx.getType());
            ps.setDouble(3, tx.getAmount());
            ps.setString(4, tx.getDetails());
            ps.executeUpdate();
        }
    }

    public List<Transaction> getTransactions(long userId) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM jcash_transaction WHERE user_id = ? ORDER BY date_time DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction tx = new Transaction(
                        rs.getLong("user_id"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("details")
                    );
                    tx.setTransactionId(rs.getLong("transaction_id"));
                    tx.setDateTime(rs.getString("date_time"));
                    list.add(tx);
                }
            }
        }
        return list;
    }
}
