package dto;

import java.io.Serializable;

public class ParticipantDTO implements Serializable {
    private Long id;
    private String name;
    private String birthdate;
    private int competitionCount;

    public ParticipantDTO() {}

    public ParticipantDTO(Long id, String name, String birthdate, int competitionCount) {
        this.id = id;
        this.name = name;
        this.birthdate = birthdate;
        this.competitionCount = competitionCount;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBirthdate() { return birthdate; }
    public void setBirthdate(String birthdate) { this.birthdate = birthdate; }

    public int getCompetitionCount() { return competitionCount; }
    public void setCompetitionCount(int competitionCount) { this.competitionCount = competitionCount; }
}
