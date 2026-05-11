package domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@jakarta.persistence.Entity
@Table(name="Participants")
public class Participant extends Entity<Long> {
    @Column(name="name")
    private String name;
    @Column(name = "birthdate")
    @Convert(converter = LocalDateStringConverter.class)
    private LocalDate birthdate;
    @Column(name = "competitionCount")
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
