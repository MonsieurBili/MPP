package service;

import domain.Competition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import repository.IRepositoryCompetition;
import observer.observer.event.EntityChangeEvent;
import observer.observer.event.EntityChangeEventType;
import observer.observer.event.ChangeEvent;
import observer.observer.Observer;
import observer.observer.Observable;


import java.util.ArrayList;
import java.util.List;

public class ServiceCompetition implements Service<Long, Competition>, Observable<EntityChangeEvent> {
    private static final Logger logger= LogManager.getLogger();
    private final IRepositoryCompetition repositoryCompetition;
    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();
    public ServiceCompetition(IRepositoryCompetition repositoryCompetition) {
        this.repositoryCompetition = repositoryCompetition;
    }
    @Override
        public Competition findOne(Long aLong) {
            logger.info("ServiceCompetition called for {} ",aLong);
            return repositoryCompetition.findOne(aLong);
        }

        @Override
        public Iterable<Competition> findAll() {
            logger.info("ServiceCompetition called FindAll");
            return repositoryCompetition.findAll();
        }

        @Override
        public Competition save(Competition entity) {
            logger.info("ServiceCompetition called save");
            Competition saved = repositoryCompetition.save(entity);
            notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.ADD, saved));
            return saved;
        }

        @Override
        public Competition update(Competition entity) {
            logger.info("ServiceCompetition called update for {} ",entity);
            Competition updated = repositoryCompetition.update(entity);
            notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.UPDATE, updated));
            return updated;
        }

        @Override
        public Competition delete(Long aLong) {
            logger.info("ServiceCompetition called delete for {} ",aLong);
            Competition deleted = repositoryCompetition.delete(aLong);
            notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.DELETE, aLong));
            return deleted;
        }
        public void enroll(Long partId,Long compid)
        {
            repositoryCompetition.enroll(partId,compid);
            notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.UPDATE, compid));
            logger.info("ServiceCompetition called enroll for {} ",partId);
        }

        @Override
        public void addObserver(Observer<EntityChangeEvent> e) {
            observers.add(e);
        }

        @Override
        public void removeObserver(Observer<EntityChangeEvent> e) {
            observers.remove(e);
        }

        @Override
        public void notifyObservers(EntityChangeEvent e) {
            observers.forEach(o -> o.update(e));
        }

        public void unroll(Long participantID,Long competitionId)
        {
            this.repositoryCompetition.unroll(participantID,competitionId);
            notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.UPDATE, competitionId));
        }
}
