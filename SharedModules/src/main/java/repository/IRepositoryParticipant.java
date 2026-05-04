package repository;

import domain.Participant;

public interface IRepositoryParticipant extends RepositoryCrud<Long,Participant> {
        Participant findOneByName(String name);
}
