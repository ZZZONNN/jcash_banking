package jcash.ui;

import jcash.database.DatabaseConnection;
import jcash.database.UserDAO;
import jcash.model.User;
import jcash.service.JCashService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.sql.SQLException;

public class JCashApp extends Application {

    private static Stage primaryStage;
    static final JCashService service = new JCashService();
    static final UserDAO userDAO = new UserDAO();

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("JCash Banking");
        stage.setResizable(false);

        try {
            DatabaseConnection.getConnection();
            userDAO.setupTables();
            userDAO.seedUsers();
        } catch (SQLException e) {
            showError("Database Error", "Could not connect to database:\n" + e.getMessage());
        }

        StackPane splash = new StackPane();
        splash.setStyle("-fx-background-color: #1565C0;");
        stage.setScene(new Scene(splash, 430, 600));
        stage.show();

        Platform.runLater(JCashApp::showLogin);
    }

    static void showLogin() {
        primaryStage.setScene(LoginView.build());
    }

    static void showDashboard(User user) {
        primaryStage.setScene(DashboardView.build(user));
    }

    static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        DatabaseConnection.closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
