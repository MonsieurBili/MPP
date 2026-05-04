package repository;

import domain.User;

public interface IRepositoryUser extends RepositoryCrud<Long, User>{

//    User save(User entity);
//    User findOne(Long id);
//    List<User> findAll();
      User findBy(String username,String password);
}
