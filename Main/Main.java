package jcash.main;

import jcash.database.DatabaseConnection;
import jcash.database.UserDAO;
import jcash.model.User;
import jcash.service.JCashService;
import jcash.util.InputUtil;
import jcash.util.PerformanceUtil;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    private static final JCashService service = new JCashService();
    private static final UserDAO userDAO = new UserDAO();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Connecting to database...");
        try {
            DatabaseConnection.getConnection();
            userDAO.setupTables();
            userDAO.seedUsers();
            System.out.println("Connected.\n");
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            return;
        }

        long sessionStart = PerformanceUtil.startTimer();

        System.out.println("================================");
        System.out.println("   Welcome to JCash Banking!   ");
        System.out.println("================================");

        User loggedInUser = null;

        int menuChoice;
        do {
            printStartMenu();
            try {
                menuChoice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                menuChoice = -1;
            }
            System.out.println();

            switch (menuChoice) {
                case 1: loggedInUser = doLogin();   break;
                case 2: createAccount();            break;
                case 0: break;
                default: System.out.println("  Invalid choice. Try again.");
            }
        } while (menuChoice != 0 && loggedInUser == null);

        if (menuChoice == 0 || loggedInUser == null) {
            System.out.println("  Goodbye!");
            DatabaseConnection.closeConnection();
            return;
        }

        System.out.printf("%n  Current Balance: PHP %.2f%n%n", service.checkBalance(loggedInUser));

        int choice;
        do {
            printMenu();
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                choice = -1;
            }
            System.out.println();

            switch (choice) {
                case 1: showBalance(loggedInUser);   break;
                case 2: cashIn(loggedInUser);        break;
                case 3: transfer(loggedInUser);      break;
                case 4: showLogs(loggedInUser);      break;
                case 5: showPerformanceInfo();       break;
                case 0: System.out.println("  Logged out. Goodbye!"); break;
                default: System.out.println("  Invalid choice. Try again.");
            }
        } while (choice != 0);

        PerformanceUtil.stopTimer(sessionStart, "Session");
        DatabaseConnection.closeConnection();
    }

    private static void printStartMenu() {
        System.out.println("================================");
        System.out.println("         JCash Banking          ");
        System.out.println("================================");
        System.out.println("  [1] Login");
        System.out.println("  [2] Create Account");
        System.out.println("  [0] Exit");
        System.out.println("================================");
        System.out.print("  Enter choice: ");
    }

    private static User doLogin() {
        int attempts    = 0;
        int maxAttempts = 3;

        while (attempts < maxAttempts) {
            String mobileNumber = InputUtil.getString(sc, "  Mobile Number : ");
            String pin          = InputUtil.getString(sc, "  PIN           : ");

            try {
                User found = userDAO.findByMobile(mobileNumber);
                if (found == null) {
                    attempts++;
                    System.out.println("  Mobile number not found. Attempts left: " + (maxAttempts - attempts));
                    continue;
                }

                User loggedInUser = service.login(mobileNumber, pin);
                if (loggedInUser != null) {
                    System.out.println("\n  Login successful! Welcome, " + loggedInUser.getFullName() + "!");
                    return loggedInUser;
                } else {
                    attempts++;
                    System.out.println("  Incorrect PIN. Attempts left: " + (maxAttempts - attempts));
                }
            } catch (SQLException e) {
                System.err.println("  Login error: " + e.getMessage());
                return null;
            }
        }

        System.out.println("  Too many failed attempts. Access denied.");
        return null;
    }

    private static void createAccount() {
        System.out.println("--- Create Account ---");
        String mobileNumber = InputUtil.getString(sc, "  Mobile Number : ");

        try {
            if (userDAO.findByMobile(mobileNumber) != null) {
                System.out.println("  Mobile number already registered.");
                return;
            }
        } catch (SQLException e) {
            System.err.println("  Error: " + e.getMessage());
            return;
        }

        String pin      = InputUtil.getString(sc, "  PIN           : ");
        String fullName = InputUtil.getString(sc, "  Full Name     : ");

        User newUser = new User(0, mobileNumber, pin, fullName, 0.00);

        try {
            userDAO.insertUser(newUser);
            System.out.println("  Account created successfully! You may now log in.");
        } catch (SQLException e) {
            System.err.println("  Error creating account: " + e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println("================================");
        System.out.println("         JCash Banking          ");
        System.out.println("================================");
        System.out.println("  [1] Check Balance");
        System.out.println("  [2] Cash In");
        System.out.println("  [3] Transfer Money");
        System.out.println("  [4] Transaction Logs");
        System.out.println("  [5] Performance Info");
        System.out.println("  [0] Logout");
        System.out.println("================================");
        System.out.print("  Enter choice: ");
    }

    private static void showBalance(User user) {
        System.out.println("--- Check Balance ---");
        System.out.printf("  Balance: PHP %.2f%n", service.checkBalance(user));
    }

    private static void cashIn(User user) {
        System.out.println("--- Cash In ---");
        double amount = InputUtil.getPositiveDouble(sc, "  Amount: PHP ");

        long start = PerformanceUtil.startTimer();
        service.cashIn(user, amount);
        PerformanceUtil.stopTimer(start, "Cash-in");

        System.out.printf("  New Balance: PHP %.2f%n", user.getBalance());
    }

    private static void transfer(User user) {
        System.out.println("--- Transfer Money ---");
        String receiverMobile = InputUtil.getString(sc,         "  Receiver Mobile : ");
        double amount         = InputUtil.getPositiveDouble(sc,  "  Amount          : PHP ");

        long start = PerformanceUtil.startTimer();
        service.transfer(user, receiverMobile, amount);
        PerformanceUtil.stopTimer(start, "Transfer");
    }

    private static void showLogs(User user) {
        System.out.println("--- Transaction Logs ---");
        long start = PerformanceUtil.startTimer();
        service.showTransactionLogs(user);
        PerformanceUtil.stopTimer(start, "Load logs");
    }

    private static void showPerformanceInfo() {
        System.out.println("--- Performance Info ---");
        PerformanceUtil.printJvmInfo();
    }
}
