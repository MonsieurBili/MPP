package org.example;

import domain.Competition;
import domain.Participant;
import domain.User;
import dto.CompetitionDTO;
import dto.DTOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import repository.IRepositoryCompetition;
import repository.IRepositoryParticipant;
import repository.IRepositoryUser;
import service.ServiceAuth;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.StreamSupport;

public class ServicesImpl implements IServices{
    private final IRepositoryUser repositoryUser;
    private final IRepositoryParticipant repositoryParticipant;
    private final IRepositoryCompetition repositoryCompetition;
    private Map<Long, SwimObserver> loggedClients;

    private static Logger logger = LogManager.getLogger(ServicesImpl.class);

    public ServicesImpl(IRepositoryUser serviceUser, IRepositoryParticipant serviceParticipant, IRepositoryCompetition serviceCompetition) {
        this.repositoryUser = serviceUser;
        this.repositoryParticipant = serviceParticipant;
        this.repositoryCompetition = serviceCompetition;
        loggedClients = new ConcurrentHashMap<>();
    }

    @Override
    public User login(String username, String password, SwimObserver client) throws RuntimeException {
        ServiceAuth serviceAuth = new ServiceAuth(repositoryUser);
        Optional<User> userR = serviceAuth.login(username, password);
        if (userR.isPresent()){
            logger.info("User was found!");
            if(loggedClients.get(userR.get().getId())!=null)
                throw new RuntimeException("User already logged in.");
            loggedClients.put(userR.get().getId(), client);

        }
        else
            userR = null;
        return  userR.get();
    }

    @Override
    public void logout(User user, SwimObserver client) throws RuntimeException {

    }

    @Override
    public void register(User user) throws RuntimeException {
        if (user == null || user.getUsername() == null || user.getUsername().trim().isEmpty()
                || user.getPassword() == null || user.getPassword().trim().isEmpty()
                || user.getCity() == null || user.getCity().trim().isEmpty()) {
            throw new RuntimeException("All fields are required.");
        }

        Iterable<User> users = repositoryUser.findAll();
        for (User existing : users) {
            if (existing.getUsername() != null && existing.getUsername().equals(user.getUsername())) {
                throw new RuntimeException("Username already exists.");
            }
        }

        ServiceAuth serviceAuth = new ServiceAuth(repositoryUser);
        serviceAuth.register(user.getUsername(), user.getPassword(), user.getCity());
    }

    @Override
    public Iterable<Competition> findAllCompetitions() throws RuntimeException {
        Iterable<Competition> competitions = repositoryCompetition.findAll();
        long count = StreamSupport.stream(competitions.spliterator(), false).count();
        logger.info("Found {} competitions",count);
       return repositoryCompetition.findAll();
    }

    @Override
    public void enroll(String name, LocalDate birthDate, Long competitionId) throws RuntimeException {
        Participant participant = repositoryParticipant.findOneByName(name);

        if (participant == null) {
            logger.info("Creating new participant: " + name);
            participant = new Participant(name, birthDate);
            participant.setCompetitionCount(1);
            repositoryParticipant.save(participant);
            participant = repositoryParticipant.findOneByName(name);
        } else {
            logger.info("Participant already exists" + name);
            participant.setCompetitionCount(participant.getCompetitionCount() + 1);
            repositoryParticipant.update(participant);
        }

        Competition competition = repositoryCompetition.findOne(competitionId);
        if (competition == null) {
            throw new RuntimeException("Competition with ID " + competitionId + " not found.");
        }
        final Participant newpart = participant;
        if (competition.getParticipantList() != null &&
                competition.getParticipantList().stream().anyMatch(p -> p.getId().equals(newpart.getId()))) {
            throw new RuntimeException("Participant is already enrolled in this competition.");
        }
        repositoryCompetition.enroll(participant.getId(), competitionId);
        Competition updatedComp = repositoryCompetition.findOne(competitionId);
        notifyAllClients(updatedComp);
    }
    @Override
    public void unroll(Long partId, Long compId) throws RuntimeException {
        repositoryCompetition.unroll(partId, compId);
        Competition updatedCompetition = repositoryCompetition.findOne(compId);
        if (updatedCompetition != null) {
            notifyAllClients(updatedCompetition);
        }
    }

    @Override
    public Iterable<Participant> findAllParticipants() throws RuntimeException {
        Iterable<Participant>  participants = repositoryParticipant.findAll();
        long count = StreamSupport.stream(participants.spliterator(), false).count();
        logger.info("Found {} participants",count);
        return repositoryParticipant.findAll();
    }

    @Override
    public Participant findParticipantByName(String name) throws RuntimeException {
        Participant p = null;
        p = repositoryParticipant.findOneByName(name);
        if (p != null)
            return p;
        else
            logger.error("Participant with name " + name + " not found");
            throw new RuntimeException("Participant with name " + name + " not found");
    }

    private void notifyAllClients(Competition competition) {
        logger.info("CALLEDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD");
        logger.info("Notifying all clients about competition change: " + competition.getId());

        CompetitionDTO dto = DTOUtils.getDTO(competition);

        ExecutorService executor = Executors.newFixedThreadPool(5);

        for (SwimObserver client : loggedClients.values()) {
            executor.execute(() -> {
                try {
                    client.updateCompetitions(competition);
                } catch (Exception e) {
                    logger.error("Error notifying client: " + e.getMessage());
                }
            });
        }
        executor.shutdown();
    }
}
