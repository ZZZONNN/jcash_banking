package jcash.ui;

import jcash.model.Transaction;
import jcash.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.util.List;

public class DashboardView {

    private static final String FIELD_STYLE =
        "-fx-background-color: #F5F5F5; -fx-border-color: #E0E0E0; " +
        "-fx-border-radius: 8; -fx-background-radius: 8; " +
        "-fx-padding: 10; -fx-font-size: 13px;";

    private static final String BTN_BASE =
        "-fx-background-color: #1565C0; -fx-text-fill: white; " +
        "-fx-font-size: 13px; -fx-font-weight: bold; " +
        "-fx-padding: 11 0; -fx-background-radius: 8; -fx-cursor: hand;";

    private static final String BTN_HOVER =
        "-fx-background-color: #0D47A1; -fx-text-fill: white; " +
        "-fx-font-size: 13px; -fx-font-weight: bold; " +
        "-fx-padding: 11 0; -fx-background-radius: 8; -fx-cursor: hand;";

    static Scene build(User user) {
        VBox root = new VBox();
        root.setStyle("-fx-background-color: #F0F2F5;");

        HBox appBar = new HBox();
        appBar.setPadding(new Insets(14, 18, 14, 18));
        appBar.setStyle("-fx-background-color: #1565C0;");
        appBar.setAlignment(Pos.CENTER_LEFT);

        VBox userInfo = new VBox(2);
        Label greeting = new Label("Hello, " + firstName(user.getFullName()) + "!");
        greeting.setStyle("-fx-text-fill: #BBDEFB; -fx-font-size: 11px;");
        Label appName = new Label("JCash Banking");
        appName.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold;");
        userInfo.getChildren().addAll(greeting, appName);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: #BBDEFB; " +
            "-fx-font-size: 11px; -fx-cursor: hand; -fx-border-color: #BBDEFB; " +
            "-fx-border-radius: 12; -fx-padding: 4 12;");
        logoutBtn.setOnAction(e -> JCashApp.showLogin());

        appBar.getChildren().addAll(userInfo, spacer, logoutBtn);

        VBox balanceCard = new VBox(4);
        balanceCard.setAlignment(Pos.CENTER);
        balanceCard.setPadding(new Insets(22, 20, 22, 20));
        balanceCard.setStyle("-fx-background-color: #1976D2;");

        Label balanceLbl = new Label("Current Balance");
        balanceLbl.setStyle("-fx-text-fill: #BBDEFB; -fx-font-size: 12px;");

        Label balanceAmt = new Label(formatPHP(user.getBalance()));
        balanceAmt.setStyle("-fx-text-fill: white; -fx-font-size: 30px; -fx-font-weight: bold;");

        balanceCard.getChildren().addAll(balanceLbl, balanceAmt);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: #F0F2F5;");
        VBox.setVgrow(tabs, Priority.ALWAYS);

        tabs.getTabs().addAll(
            new Tab("Cash In",      buildCashInTab(user, balanceAmt)),
            new Tab("Transfer",     buildTransferTab(user, balanceAmt)),
            new Tab("Transactions", buildLogsTab(user))
        );

        root.getChildren().addAll(appBar, balanceCard, tabs);
        return new Scene(root, 430, 600);
    }


    private static Node buildCashInTab(User user, Label balanceAmt) {
        VBox content = new VBox(14);
        content.setPadding(new Insets(22));

        Label title = sectionTitle("Add Money");

        TextField amtField = styledField("Enter amount");
        Label statusLbl = new Label();
        statusLbl.setWrapText(true);
        statusLbl.setStyle("-fx-font-size: 12px;");

        Button btn = primaryButton("Cash In");
        btn.setOnAction(e -> {
            statusLbl.setText("");
            try {
                double amount = Double.parseDouble(amtField.getText().trim());
                if (amount <= 0) {
                    err(statusLbl, "Amount must be greater than zero.");
                    return;
                }
                JCashApp.service.cashIn(user, amount);
                balanceAmt.setText(formatPHP(user.getBalance()));
                ok(statusLbl, String.format("Successfully added %s!", formatPHP(amount)));
                amtField.clear();
            } catch (NumberFormatException ex) {
                err(statusLbl, "Please enter a valid number.");
            }
        });

        content.getChildren().addAll(title, fieldGroup("Amount (PHP)", amtField), btn, statusLbl);
        return content;
    }


    private static Node buildTransferTab(User user, Label balanceAmt) {
        VBox content = new VBox(12);
        content.setPadding(new Insets(22));

        Label title = sectionTitle("Send Money");

        TextField receiverField = styledField("e.g. 09123456789");
        TextField amtField      = styledField("Enter amount");

        Label statusLbl = new Label();
        statusLbl.setWrapText(true);
        statusLbl.setStyle("-fx-font-size: 12px;");

        Button btn = primaryButton("Send Money");
        btn.setOnAction(e -> {
            statusLbl.setText("");
            String receiverMobile = receiverField.getText().trim();
            String amtText        = amtField.getText().trim();

            if (receiverMobile.isEmpty() || amtText.isEmpty()) {
                err(statusLbl, "Please fill in all fields.");
                return;
            }
            try {
                double amount = Double.parseDouble(amtText);
                if (amount <= 0) {
                    err(statusLbl, "Amount must be greater than zero.");
                    return;
                }
                if (receiverMobile.equals(user.getMobileNumber())) {
                    err(statusLbl, "Cannot transfer to yourself.");
                    return;
                }
                User receiver = JCashApp.userDAO.findByMobile(receiverMobile);
                if (receiver == null) {
                    err(statusLbl, "Receiver not found.");
                    return;
                }
                if (user.getBalance() < amount) {
                    err(statusLbl, "Insufficient balance.");
                    return;
                }
                JCashApp.service.transfer(user, receiverMobile, amount);
                balanceAmt.setText(formatPHP(user.getBalance()));
                ok(statusLbl, String.format("%s sent to %s!", formatPHP(amount), receiver.getFullName()));
                receiverField.clear();
                amtField.clear();
            } catch (NumberFormatException ex) {
                err(statusLbl, "Please enter a valid number.");
            } catch (SQLException ex) {
                err(statusLbl, "Error: " + ex.getMessage());
            }
        });

        content.getChildren().addAll(
            title,
            fieldGroup("Receiver Mobile Number", receiverField),
            fieldGroup("Amount (PHP)", amtField),
            btn,
            statusLbl
        );
        return content;
    }


    @SuppressWarnings("unchecked")
    private static Node buildLogsTab(User user) {
        VBox content = new VBox(10);
        content.setPadding(new Insets(16));

        Label title = sectionTitle("Transaction History");

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle(
            "-fx-background-color: #E3F2FD; -fx-text-fill: #1565C0; " +
            "-fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 5 12; -fx-background-radius: 6;");

        HBox titleRow = new HBox(8, title, new Region(), refreshBtn);
        HBox.setHgrow(titleRow.getChildren().get(1), Priority.ALWAYS);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        TableView<Transaction> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No transactions yet."));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType()));

        TableColumn<Transaction, String> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(d ->
            new SimpleStringProperty(String.format("%.2f", d.getValue().getAmount())));

        TableColumn<Transaction, String> detailsCol = new TableColumn<>("Details");
        detailsCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetails()));

        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date/Time");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDateTime()));

        table.getColumns().addAll(typeCol, amtCol, detailsCol, dateCol);

        Runnable load = () -> {
            try {
                List<Transaction> logs = JCashApp.userDAO.getTransactions(user.getUserId());
                table.getItems().setAll(logs);
            } catch (SQLException ex) {
                table.setPlaceholder(new Label("Error loading transactions."));
            }
        };
        load.run();
        refreshBtn.setOnAction(e -> load.run());

        content.getChildren().addAll(titleRow, table);
        return content;
    }


    private static TextField styledField(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setStyle(FIELD_STYLE);
        return f;
    }

    private static VBox fieldGroup(String labelText, Control field) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #616161;");
        return new VBox(4, lbl, field);
    }

    private static Label sectionTitle(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #212121;");
        return l;
    }

    private static Button primaryButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(BTN_BASE);
        btn.setOnMouseEntered(e -> btn.setStyle(BTN_HOVER));
        btn.setOnMouseExited(e -> btn.setStyle(BTN_BASE));
        return btn;
    }

    private static void err(Label lbl, String msg) {
        lbl.setStyle("-fx-text-fill: #E53935; -fx-font-size: 12px;");
        lbl.setText(msg);
    }

    private static void ok(Label lbl, String msg) {
        lbl.setStyle("-fx-text-fill: #2E7D32; -fx-font-size: 12px;");
        lbl.setText(msg);
    }

    private static String formatPHP(double amount) {
        return String.format("PHP %.2f", amount);
    }

    private static String firstName(String fullName) {
        return fullName.split(" ")[0];
    }
}
