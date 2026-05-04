package controller;

import domain.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.IServices;
import org.example.SwimObserver;
import service.ServiceAuth;
import service.ServiceCompetition;
import service.ServiceParticipant;

import java.io.IOException;
import java.util.Optional;

public class LoginController{
    private static final Logger logger= LogManager.getLogger();
    @FXML
    private TextField textFieldUsername;

    @FXML
    private PasswordField passwordFieldPassword;

    @FXML
    private Label labelError;

    private Stage stage;
    private IServices server;

    public void setServer(IServices server) {
        this.server = server;
    }
    public void setStage(Stage stage) {
        this.stage = stage;
    }
    @FXML
    public void initialize() {
        labelError.setVisible(false);
        passwordFieldPassword.setOnAction(event -> handleLogin());

    }

    @FXML
    public void handleLogin() {
        String username = textFieldUsername.getText().trim();
        String password = passwordFieldPassword.getText().trim();

        if (username.isEmpty()) {
            showError("Write Username");
            return;
        }

        if (password.isEmpty()) {
            showError("Write password!");
            return;
        }


        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/MainView.fxml"));
            Parent root = loader.load();
            MainViewController mainViewController = loader.getController();
            User loggedUser = server.login(username, password,mainViewController);
            logger.info("Succesfull login for: " + username);
            labelError.setVisible(false);
            mainViewController.setServer(server);
            mainViewController.setStage(stage);
            mainViewController.setUser(loggedUser);


            Scene scene = new Scene(root);

            stage.setScene(scene);

            stage.setTitle("Main competitions page");

            stage.show();
        } catch (IOException e) {
            logger.error("Error at loading MainView.fxml", e);
            showError("Eroare at loading the interface");
        } catch (Exception e) {
            logger.error("Login failed: " + e.getMessage());
            showError(e.getMessage());
            passwordFieldPassword.clear();
        }
    }

    @FXML
    public void handleRegister() {
        logger.info("Opening register view");
    try{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/RegisterPage.fxml"));

        Parent root = loader.load();

        RegisterController registerController = loader.getController();

        registerController.setStage(stage);
        registerController.setServer(server);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Swimming User Office - Register");
        stage.show();

    } catch (IOException e) {
        e.printStackTrace();
        showError("Can't load register");
        logger.error("Failed to load register");
    }
    }

    private void showError(String message) {
        labelError.setText(message);
        labelError.setVisible(true);
    }
}
