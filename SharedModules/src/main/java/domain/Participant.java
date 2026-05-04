package domain;

import java.time.LocalDate;

public class Participant extends Entity<Long> {
    private String name;
    private LocalDate birthdate;
    private int competitionCount;

    public Participant(String name,LocalDate birthdate){
        this.name=name;
        this.birthdate=birthdate;
        this.competitionCount=1;
    }
    public Participant()
    {

    }
    public LocalDate getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(LocalDate birthdate) {
        this.birthdate = birthdate;
    }

    public int getCompetitionCount() {
        return competitionCount;
    }

    public void setCompetitionCount(int competitionCount) {
        this.competitionCount = competitionCount;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "The participant name is: " + this.name +  " and his birthday is " + birthdate + " and he is participating in " + String.valueOf(this.competitionCount);
    }
}
