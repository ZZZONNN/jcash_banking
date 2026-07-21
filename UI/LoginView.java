package jcash.ui;

import jcash.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.sql.SQLException;

public class LoginView {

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

    static Scene build() {
        VBox root = new VBox();
        root.setStyle("-fx-background-color: #1565C0;");

        VBox header = new VBox(6);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(44, 30, 36, 30));

        Label logo = new Label("JCash");
        logo.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label tagline = new Label("Banking Made Simple");
        tagline.setStyle("-fx-font-size: 13px; -fx-text-fill: #BBDEFB;");

        header.getChildren().addAll(logo, tagline);

        VBox card = new VBox(14);
        card.setPadding(new Insets(28, 28, 28, 28));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 18 18 0 0;");
        VBox.setVgrow(card, Priority.ALWAYS);

        String activeStyle =
            "-fx-background-color: #1565C0; -fx-text-fill: white; " +
            "-fx-font-size: 12px; -fx-padding: 8 18; -fx-background-radius: 20; -fx-cursor: hand;";
        String inactiveStyle =
            "-fx-background-color: transparent; -fx-text-fill: #9E9E9E; " +
            "-fx-font-size: 12px; -fx-padding: 8 18; -fx-background-radius: 20; -fx-cursor: hand;";

        Button loginTab = new Button("Login");
        Button createTab = new Button("Create Account");
        loginTab.setStyle(activeStyle);
        createTab.setStyle(inactiveStyle);

        HBox tabs = new HBox(4, loginTab, createTab);
        tabs.setAlignment(Pos.CENTER_LEFT);

        VBox loginForm  = buildLoginForm();
        VBox createForm = buildCreateForm();
        createForm.setVisible(false);
        createForm.setManaged(false);

        loginTab.setOnAction(e -> {
            loginTab.setStyle(activeStyle);
            createTab.setStyle(inactiveStyle);
            loginForm.setVisible(true);  loginForm.setManaged(true);
            createForm.setVisible(false); createForm.setManaged(false);
        });
        createTab.setOnAction(e -> {
            createTab.setStyle(activeStyle);
            loginTab.setStyle(inactiveStyle);
            createForm.setVisible(true);  createForm.setManaged(true);
            loginForm.setVisible(false);  loginForm.setManaged(false);
        });

        card.getChildren().addAll(tabs, loginForm, createForm);
        root.getChildren().addAll(header, card);

        return new Scene(root, 430, 600);
    }

    private static VBox buildLoginForm() {
        VBox form = new VBox(12);

        TextField mobileField = styledField("e.g. 09123456789");
        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Enter your PIN");
        pinField.setStyle(FIELD_STYLE);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #E53935; -fx-font-size: 12px;");
        errorLabel.setWrapText(true);

        Button loginBtn = new Button("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle(BTN_BASE);
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(BTN_HOVER));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(BTN_BASE));

        Runnable doLogin = () -> {
            String mobile = mobileField.getText().trim();
            String pin    = pinField.getText().trim();
            errorLabel.setText("");

            if (mobile.isEmpty() || pin.isEmpty()) {
                errorLabel.setText("Please fill in all fields.");
                return;
            }
            try {
                User found = JCashApp.userDAO.findByMobile(mobile);
                if (found == null) {
                    errorLabel.setText("Mobile number not found.");
                    return;
                }
                User user = JCashApp.service.login(mobile, pin);
                if (user != null) {
                    JCashApp.showDashboard(user);
                } else {
                    errorLabel.setText("Incorrect PIN. Please try again.");
                    pinField.clear();
                }
            } catch (SQLException ex) {
                errorLabel.setText("Login error: " + ex.getMessage());
            }
        };

        loginBtn.setOnAction(e -> doLogin.run());
        pinField.setOnAction(e -> doLogin.run());

        form.getChildren().addAll(
            fieldGroup("Mobile Number", mobileField),
            fieldGroup("PIN", pinField),
            errorLabel,
            loginBtn
        );
        return form;
    }

    private static VBox buildCreateForm() {
        VBox form = new VBox(10);

        TextField nameField   = styledField("Your full name");
        TextField mobileField = styledField("e.g. 09123456789");
        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Choose a PIN");
        pinField.setStyle(FIELD_STYLE);

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 12px;");
        statusLabel.setWrapText(true);

        Button createBtn = new Button("Create Account");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        createBtn.setStyle(BTN_BASE);
        createBtn.setOnMouseEntered(e -> createBtn.setStyle(BTN_HOVER));
        createBtn.setOnMouseExited(e -> createBtn.setStyle(BTN_BASE));

        createBtn.setOnAction(e -> {
            String name   = nameField.getText().trim();
            String mobile = mobileField.getText().trim();
            String pin    = pinField.getText().trim();
            statusLabel.setText("");

            if (name.isEmpty() || mobile.isEmpty() || pin.isEmpty()) {
                statusLabel.setStyle("-fx-text-fill: #E53935; -fx-font-size: 12px;");
                statusLabel.setText("Please fill in all fields.");
                return;
            }
            try {
                if (JCashApp.userDAO.findByMobile(mobile) != null) {
                    statusLabel.setStyle("-fx-text-fill: #E53935; -fx-font-size: 12px;");
                    statusLabel.setText("Mobile number already registered.");
                    return;
                }
                User newUser = new User(0, mobile, pin, name, 0.00);
                JCashApp.userDAO.insertUser(newUser);
                statusLabel.setStyle("-fx-text-fill: #2E7D32; -fx-font-size: 12px;");
                statusLabel.setText("Account created! You can now log in.");
                nameField.clear(); mobileField.clear(); pinField.clear();
            } catch (SQLException ex) {
                statusLabel.setStyle("-fx-text-fill: #E53935; -fx-font-size: 12px;");
                statusLabel.setText("Error: " + ex.getMessage());
            }
        });

        form.getChildren().addAll(
            fieldGroup("Full Name", nameField),
            fieldGroup("Mobile Number", mobileField),
            fieldGroup("PIN", pinField),
            statusLabel,
            createBtn
        );
        return form;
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
        VBox group = new VBox(4, lbl, field);
        return group;
    }
}
