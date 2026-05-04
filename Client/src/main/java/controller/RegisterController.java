package controller;

import domain.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.IServices;

import java.io.IOException;

public class RegisterController {
    @FXML
    private TextField textFieldUsername;
    @FXML
    private TextField textFieldPassword;
    @FXML
    private TextField textFieldCity;
    @FXML private Label labelMessage;

    private IServices server;
    private Stage stage;

    public void setServer(IServices server) {
        this.server = server;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    public void handleRegister() {
        String username = textFieldUsername.getText().trim();
        String password = textFieldPassword.getText().trim();
        String city = textFieldCity.getText().trim();

        if (username.isEmpty() || password.isEmpty() || city.isEmpty()) {
            showMessage("All fields are required!", "#f44336");
            return;
        }
        try {
            server.register(new User(username, password, city));

            showMessage("Account created! Redirecting...", "#4CAF50");
            goToLogin();
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage(), "#f44336");
        }
    }

    private void goToLogin() throws IOException {
        javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/LoginPage.fxml"));
        javafx.scene.Parent root = loader.load();
        LoginController loginController = loader.getController();
        loginController.setServer(server);
        loginController.setStage(stage);
        stage.setScene(new javafx.scene.Scene(root));
        stage.setTitle("Login Window");
        stage.show();
    }

    private void showMessage(String text, String colorHex) {
        labelMessage.setText(text);
        labelMessage.setStyle("-fx-font-size: 12; -fx-text-fill: " + colorHex + ";");
        labelMessage.setVisible(true);
    }
}
