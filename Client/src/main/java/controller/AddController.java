package controller;

import domain.Competition;
import domain.Participant;
import domain.User;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.IServices;
import service.ServiceCompetition;
import service.ServiceParticipant;


import java.time.LocalDate;
import java.util.List;

public class AddController {
    private static final Logger logger= LogManager.getLogger();
    private Competition competition;
    private Stage stage;
    private IServices server;
    private User loggedUser;

    @FXML
    private TextField PartName;

    @FXML
    private DatePicker PartBirth;

    public void setServer(IServices server) {
        this.server = server;
    }

    public void setContext(Competition competition, User user, Stage stage) {
        this.competition = competition;
        this.loggedUser = user;
        this.stage = stage;
    }

    @FXML
    public void handleSave() {
        String name = PartName.getText().trim();
        LocalDate birthDate = PartBirth.getValue();
        if (name.isEmpty() || birthDate == null) {
            showAlert("Error", "Write your dob", Alert.AlertType.WARNING);
            return;
        }

        try {
            server.enroll(name, birthDate, competition.getId());
            this.stage.close();

        } catch (Exception e) {
            showAlert("Error at singup", e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    @FXML
    public void handleCancel() {
        stage.close();
    }


//
//            found.setCompetitionCount(found.getCompetitionCount()+1);
//            List<Participant> participants = competition.getParticipantList();
//            final Participant finalFound = found;
//            if (participants.stream().anyMatch(x->x.getId().equals(finalFound.getId())))
//            {
//                Alert alert = new Alert(Alert.AlertType.WARNING);
//                alert.setTitle("Warning");
//                alert.setHeaderText("Warning");
//                alert.setContentText("This participant already exists in this competition");
//                alert.showAndWait();
//            }
//            else
//            {
//                List<Participant> parts = competition.getParticipantList();
//                parts.add(found);
//                serviceParticipant.update(found);
//                found = serviceParticipant.fineOneByName(Name);
//                competition.setParticipantList(competition.getParticipantList());
//                serviceCompetition.enroll(found.getId(), competition.getId());
//                stage.close();
//            }

}
