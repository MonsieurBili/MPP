package controller;

import domain.Competition;
import domain.User;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
import util.Style;
import observer.observer.event.EntityChangeEvent;
import observer.observer.event.EntityChangeEventType;
import observer.observer.event.ChangeEvent;
import observer.observer.Observer;
import observer.observer.Observable;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class MainViewController implements SwimObserver {
    @FXML
    private TableView<Competition> tableViewCompetition;
    @FXML
    private TableColumn<Competition,Long> tableId;
    @FXML
    private TableColumn<Competition,Integer> tableLength;
    @FXML
    private TableColumn<Competition, String> tableStyle;
    @FXML
    private TableColumn<Competition,Integer> tableSize;
    private Stage stage;

    private ObservableList<Competition> model =  FXCollections.observableArrayList();
    private static final Logger logger= LogManager.getLogger();

    private IServices server;
    private User loggedUser;

    private final List<ParticipantViewController> openParticipantViews = new ArrayList<>();

    public void setServer(IServices server) {
        this.server = server;
        initModel();
    }
    public void setStage(Stage stage) {
        this.stage = stage;
    }
    public void setUser(User user) {
        this.loggedUser = user;
    }
    @FXML
    public void initialize() {
        tableId.setCellValueFactory(new PropertyValueFactory<>("id"));
        tableLength.setCellValueFactory(new PropertyValueFactory<>("length"));
        tableStyle.setCellValueFactory(cellData -> {
            Style style = cellData.getValue().getStyle();
            return new javafx.beans.property.ReadOnlyObjectWrapper<>(style != null ? style.toString() : "");
        });
        tableSize.setCellValueFactory(cellData ->{
            Competition competition = cellData.getValue();
                    return new javafx.beans.property.ReadOnlyObjectWrapper<>(competition.getParticipantCount());
                });
        tableViewCompetition.setItems(model);


        tableViewCompetition.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Competition selectedCompetition = tableViewCompetition.getSelectionModel().getSelectedItem();
                if (selectedCompetition != null) {
                    showParticipantsView(selectedCompetition);
                }
            }
        });

        tableViewCompetition.setItems(model);

    }
    private void showParticipantsView(Competition competition) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ParticipantView.fxml"));
            Parent root = loader.load();

            ParticipantViewController controller = loader.getController();

            controller.setServer(server);
            controller.setData(competition, loggedUser,stage);

            Stage newStage = new Stage();
            newStage.setTitle("Participants for " + competition.getLength() + " " + competition.getStyle());
            newStage.setScene(new Scene(root));
            openParticipantViews.add(controller);
            newStage.setOnHidden(event -> openParticipantViews.remove(controller));
            newStage.show();

        } catch (IOException e) {
            logger.error("Failed to load Participants View", e);
        }
    }
    public void initModel() {
        try {
            logger.info("Fetching competitions from server...");
            Iterable<Competition> competitions = server.findAllCompetitions();

            List<Competition> competitionList = StreamSupport
                    .stream(competitions.spliterator(), false)
                    .collect(Collectors.toList());

            model.setAll(competitionList);
        } catch (Exception e) {
            logger.error("Error fetching competitions: " + e.getMessage());
        }
    }



    @Override
    public void updateCompetitions(Competition competition) throws Exception {
        if (competition == null) {
            return;
        }
        Platform.runLater(() -> {
            for (int i = 0; i < model.size(); i++) {
                Competition current = model.get(i);
                if (current.getId() != null && current.getId().equals(competition.getId())) {
                    model.set(i, competition);
                    openParticipantViews.forEach(view -> {
                        try {
                            view.updateCompetitions(competition);
                        } catch (Exception e) {
                            logger.error("Error updating participants view", e);
                        }
                    });
                    return;
                }
            }
            model.add(competition);
            openParticipantViews.forEach(view -> {
                try {
                    view.updateCompetitions(competition);
                } catch (Exception e) {
                    logger.error("Error updating participants view", e);
                }
            });
        });
    }
}
