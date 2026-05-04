package org.example;

import domain.Competition;

public interface SwimObserver {
    void updateCompetitions(Competition competition) throws Exception;
}
