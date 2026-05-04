package controller;

import domain.Competition;
import domain.Participant;
import domain.User;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.IServices;
import org.example.SwimObserver;
import service.ServiceCompetition;
import service.ServiceParticipant;
import observer.observer.event.EntityChangeEvent;
import observer.observer.event.EntityChangeEventType;
import observer.observer.event.ChangeEvent;
import observer.observer.Observer;
import observer.observer.Observable;

import java.io.IOException;
import java.util.List;

public class ParticipantViewController implements SwimObserver {
    @FXML
    private TableView<Participant> tableViewParticipants;
    @FXML
    private TableColumn<Participant, String> columnName;
    @FXML
    private TableColumn<Participant, Integer> columnCompetitionCount;
    @FXML
    private Label labelTitle;

    private static final Logger logger= LogManager.getLogger();

    private ObservableList<Participant> model = FXCollections.observableArrayList();
    private Competition competition;
    private User loggedUser;
    private Stage stage;
    private IServices server;

    @FXML
    public void initialize() {
        columnName.setCellValueFactory(new PropertyValueFactory<>("name"));
        columnCompetitionCount.setCellValueFactory(new PropertyValueFactory<>("competitionCount"));
        tableViewParticipants.setItems(model);
    }

    public void setServer(IServices server) {
        this.server = server;
    }

    public void setData(Competition competition, User user, Stage stage) {
        this.competition = competition;
        this.loggedUser = user;
        this.stage = stage;
        labelTitle.setText("Participants for: " + competition.getStyle() + " (" + competition.getLength() + "m)");
        initModel();
    }

    public void initModel() {
            List<Participant> participants = competition.getParticipantList();
            model.setAll(participants);
    }
    @FXML
    public void handleAddParticipant() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AddParticipant.fxml"));
            Parent root = loader.load();
            AddController controller = loader.getController();
            Stage newStage = new Stage();
            controller.setServer(server);
            controller.setContext(competition, loggedUser, newStage);

            newStage.setTitle("Participants for " + competition.getLength() + " " + competition.getStyle() + " ");
            newStage.setScene(new Scene(root));
            newStage.show();
        } catch (IOException e) {
            logger.error("Failed to load Add Participants View", e);
        }


    }
    @FXML
    public void handleDeleteParticipant() {
        Participant selectedParticipant = tableViewParticipants.getSelectionModel().getSelectedItem();
        if (selectedParticipant == null) {
            Alert warning = new Alert(Alert.AlertType.WARNING);
            warning.setTitle("No selection");
            warning.setHeaderText(null);
            warning.setContentText("You didn't select anything!");
            warning.showAndWait();
            return;
        }
        try {
            server.unroll(selectedParticipant.getId(),competition.getId());
            model.remove(selectedParticipant);
            if (competition.getParticipantList() != null) {
                competition.getParticipantList().removeIf(p -> p.getId() != null && p.getId().equals(selectedParticipant.getId()));
            }
            logger.info("Unrolled Participants for " + competition.getId() + " " + selectedParticipant.getId());

        } catch (Exception e) {
            logger.error("Error at deletion", e);
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.showAndWait();
        }
    }

    @Override
    public void updateCompetitions(Competition competition) throws Exception {
        if (competition.getId().equals(this.competition.getId())) {

            Platform.runLater(() -> {
                logger.info("Updating participants list for competition: " + competition.getId());
                this.competition = competition;
                initModel();
            });
        }
    }
}
