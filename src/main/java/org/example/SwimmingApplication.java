package org.example;

import controller.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.ServiceAuth;
import service.ServiceCompetition;
import service.ServiceParticipant;
import service.ServiceUser;
import util.JDBCUtils;

import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

public class SwimmingApplication extends Application {
    private Properties props;
    private JDBCUtils dbutils;
    private IRepositoryCompetition repositoryCompetition;
    private IRepositoryParticipant repositoryParticipant;
    private IRepositoryUser repositoryUser;
    private ServiceCompetition serviceCompetition;
    private ServiceUser serviceUser;
    private ServiceParticipant serviceParticipant;
    private ServiceAuth serviceAuth;

    @Override
    public void start(Stage stage) throws IOException
    {
        props = new Properties();
        try {
            props.load(new FileReader("src/bd.config"));
        } catch (IOException e) {
            System.out.println("Cannot find bd.config " + e);
        }
        dbutils = new JDBCUtils(props);
        repositoryParticipant = new RepositoryParticipant(dbutils);
        repositoryCompetition = new RepositoryCompetition(dbutils);
        repositoryUser = new RepositoryUser(dbutils);
        serviceCompetition = new ServiceCompetition(repositoryCompetition);
        serviceUser = new ServiceUser(repositoryUser);
        serviceParticipant = new ServiceParticipant(repositoryParticipant);
        serviceAuth = new ServiceAuth(serviceUser);


        FXMLLoader loader = new FXMLLoader(getClass().getResource("/loginPage.fxml"));
        Scene scene = new Scene(loader.load());
        LoginController loginController = loader.getController();
        loginController.setServiceAuth(serviceAuth,serviceCompetition,serviceParticipant);
        loginController.setStage(stage);
        stage.setTitle("Swimming Competition - Login");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) {
        launch();
    }

}
