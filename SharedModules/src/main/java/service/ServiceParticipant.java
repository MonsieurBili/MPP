package service;

import domain.Participant;
import repository.IRepositoryParticipant;
import observer.observer.event.EntityChangeEvent;
import observer.observer.event.EntityChangeEventType;
import observer.observer.event.ChangeEvent;
import observer.observer.Observer;
import observer.observer.Observable;

import java.util.ArrayList;
import java.util.List;

public class ServiceParticipant implements Service<Long, Participant> , Observable<EntityChangeEvent> {

    private final IRepositoryParticipant repositoryParticipant;
    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();

    public  ServiceParticipant(IRepositoryParticipant repositoryParticipant) {
        this.repositoryParticipant = repositoryParticipant;
    }

    @Override
    public Participant findOne(Long aLong) {
        return repositoryParticipant.findOne(aLong);

    }

    @Override
    public Iterable<Participant> findAll() {
        return repositoryParticipant.findAll();
    }

    @Override
    public Participant save(Participant entity) {
        Participant saved = repositoryParticipant.save(entity);
        notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.ADD, saved));
        return saved;
    }

    @Override
    public Participant update(Participant entity) {
        Participant updated = repositoryParticipant.update(entity);
        notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.UPDATE, updated));
        return updated;
    }

    @Override
    public Participant delete(Long aLong) {
        Participant deleted = repositoryParticipant.delete(aLong);
        notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.DELETE, aLong));
        return deleted;
    }

    public Participant fineOneByName(String name)
    {
        return this.repositoryParticipant.findOneByName(name);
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
}
