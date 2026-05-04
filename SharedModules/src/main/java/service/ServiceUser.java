package service;

import domain.User;
import repository.IRepositoryUser;

public class ServiceUser implements Service<Long,User> {
    private final IRepositoryUser repositoryUser;
    public ServiceUser(IRepositoryUser repositoryUser) {
        this.repositoryUser = repositoryUser;
    }

    @Override
    public User findOne(Long aLong) {
        return this.repositoryUser.findOne(aLong);
    }

    @Override
    public Iterable<User> findAll() {
       return this.repositoryUser.findAll();
    }

    @Override
    public User save(User entity) {
       return this.repositoryUser.save(entity);
    }

    @Override
    public User update(User entity) {
       return this.repositoryUser.update(entity);
    }

    @Override
    public User delete(Long aLong) {
        return this.repositoryUser.delete(aLong);
    }


}
