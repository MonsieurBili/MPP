package Gui;

import controller.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import jsonprotocol.AppServicesJsonProxy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.jmx.Server;
import org.example.IServices;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class StartJsonClientFX extends Application {
    private static int defaultChatPort = 55555;
    private static String defaultServer = "localhost";

    private static Logger logger = LogManager.getLogger(StartJsonClientFX.class);

    @Override
    public void start(Stage primaryStage)throws Exception {
        logger.debug("Starting Client....");
        Properties clientProps = new Properties();
        try {
            clientProps.load(StartJsonClientFX.class.getResourceAsStream("/chatclient.properties"));
            logger.info("Client properties set {} ", clientProps);
            clientProps.list(System.out);
        } catch (IOException e) {
            logger.error("Cannot find chatclient.properties " + e);
            logger.debug("Looking for chatclient.properties in folder {}", (new File(".")).getAbsolutePath());
            return;
        }
        String serverIP = clientProps.getProperty("chat.server.host", defaultServer);
        int serverPort = defaultChatPort;

        try {
            serverPort = Integer.parseInt(clientProps.getProperty("chat.server.port"));
        } catch (NumberFormatException ex) {
            logger.error("Wrong port number " + ex.getMessage());
            logger.debug("Using default port: " + defaultChatPort);
        }
        logger.info("Using server IP " + serverIP);
        logger.info("Using server port " + serverPort);

        IServices server = new AppServicesJsonProxy(serverIP, serverPort);
        FXMLLoader loader = new FXMLLoader(
                getClass().getClassLoader().getResource("LoginPage.fxml"));
        Parent root = loader.load();
        LoginController ctrl =
                loader.<LoginController>getController();
        ctrl.setServer(server);
        ctrl.setStage(primaryStage);
        primaryStage.setTitle("Login Window");
        primaryStage.setScene(new Scene(root, 600, 430));
        primaryStage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }

}
