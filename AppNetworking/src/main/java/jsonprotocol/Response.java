package jsonprotocol;

import dto.CompetitionDTO;
import dto.ParticipantDTO;
import dto.UserDTO;

public class Response {
    private ResponseType type;
    private String errorMessage;
    private UserDTO user;
    private ParticipantDTO participant;
    private CompetitionDTO competition;
    private CompetitionDTO[] competitionDTOS;
    private ParticipantDTO[] participantDTOS;

    public Response(){

    }

    public ResponseType getType() {
        return type;
    }

    public void setType(ResponseType type) {
        this.type = type;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public ParticipantDTO getParticipant() {
        return participant;
    }
    public void setParticipant(ParticipantDTO participant) {
        this.participant = participant;
    }
    public CompetitionDTO getCompetition() {
        return competition;
    }
    public void setCompetition(CompetitionDTO competition) {
        this.competition = competition;
    }

    public CompetitionDTO[] getCompetitionDTOS() {
        return competitionDTOS;
    }
    public void setCompetitionDTOS(CompetitionDTO[] competitionDTOS) {
        this.competitionDTOS = competitionDTOS;
    }

    public ParticipantDTO[] getParticipantDTOS() {
        return participantDTOS;
    }
    public void setParticipantDTOS(ParticipantDTO[] participantDTOS) {
        this.participantDTOS = participantDTOS;
    }

    @Override
    public String toString() {
        return "Response{" +
                "type=" + type +
                ", errorMessage='" + errorMessage + '\'' +
                ", user=" + user +
                ", participant=" + participant +
                ", competition=" + competition +
                '}';
    }
}
