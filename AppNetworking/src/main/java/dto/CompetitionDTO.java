package dto;

import java.io.Serializable;
import java.util.List;

public class CompetitionDTO implements Serializable {
    private Long id;
    private int length;
    private String style;
    private List<ParticipantDTO> participants;
    private int participantCount;

    public CompetitionDTO() {}

    public CompetitionDTO(Long id, int length, String style,List<ParticipantDTO> participants) {
        this.id = id;
        this.length = length;
        this.style = style;
        this.participants = participants;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getLength() { return length; }
    public void setLength(int length) { this.length = length; }

    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }

    public List<ParticipantDTO> getParticipants() { return participants; }
    public void setParticipants(List<ParticipantDTO> participants) { this.participants = participants; }

    public int getParticipantCount() { return participantCount; }
    public void setParticipantCount(int participantCount) { this.participantCount = participantCount; }

}
