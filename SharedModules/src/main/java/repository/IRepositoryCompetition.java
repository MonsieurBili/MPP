package repository;

import domain.Competition;
import domain.Participant;

import java.util.List;

public interface IRepositoryCompetition extends RepositoryCrud<Long, Competition> {
    List<Participant> findAllParticipants(Long id);
    void unroll(Long participantId, Long competitionId);
    void enroll(Long participantId, Long competitionId);
    public List<Competition> findByLength(int length);
}
