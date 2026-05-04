package repository;

import domain.Entity;

import java.util.List;

public interface RepositoryCrud<ID,E extends Entity<ID>> {
    E findOne(ID id);
    List<E> findAll();
    E delete(ID id);
    E update(E entity);
    E save(E entity);
}
