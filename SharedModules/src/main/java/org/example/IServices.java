package org.example;

import domain.Competition;
import domain.Participant;
import domain.User;

import java.time.LocalDate;

public interface IServices {
    User login(String username,String password, SwimObserver client) throws RuntimeException;
    void logout(User user, SwimObserver client) throws RuntimeException;
    void register(User user) throws RuntimeException;

    // Competition
    Iterable<Competition> findAllCompetitions() throws RuntimeException;
    void enroll(String name, LocalDate birthDate, Long competitionId) throws RuntimeException;
    void unroll(Long partId, Long compId) throws RuntimeException;

    // Participant
    Iterable<Participant> findAllParticipants() throws RuntimeException;
    Participant findParticipantByName(String name) throws RuntimeException;
}
