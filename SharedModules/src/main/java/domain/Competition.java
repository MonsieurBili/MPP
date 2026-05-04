package domain;

import util.Style;

import java.util.ArrayList;
import java.util.List;

public class Competition extends Entity<Long>{
    private int length;
    private Style style;
    private List<Participant> participantList;
    private int participantCount;

    public Competition() {
        participantList = new ArrayList<>();
    }

    public Competition(int length, Style style) {
        this.length = length;
        this.style = style;
    }

    public Competition(int length, Style style,List<Participant> participantList) {
        this.length = length;
        this.style = style;
        this.participantList = participantList;
    }
    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public Style getStyle() {
        return style;
    }

    public void setStyle(Style style) {
        this.style = style;
    }

    public List<Participant> getParticipantList() {
        return participantList;
    }

    public void setParticipantList(List<Participant> participantList) {
        this.participantList = participantList;
    }

    public int getParticipantCount()
    {
        return (participantList != null) ? participantList.size() : 0;
    }

    public void setParticipantCount(int participantCount) {
        this.participantCount = participantCount;
    }
    @Override
    public String toString() {
        return "This competition is " + this.length + " and the style is "+ this.style + "and has " + this.participantList.size() + " participants";
    }

}
