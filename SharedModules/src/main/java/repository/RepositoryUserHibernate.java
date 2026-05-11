package repository;

import domain.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import util.HibernateUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;


public class RepositoryUserHibernate implements IRepositoryUser{

    private static final Logger logger = LogManager.getLogger(RepositoryUserHibernate.class);

    @Override
    public User findOne(Long aLong) {
        return null;
    }

    @Override
    public User findBy(String username, String password) {
        try(Session session = HibernateUtils.getSessionFactory().openSession()) {
            User userFound =  session.createSelectionQuery("FROM User where username=:usernameU AND password=:passwordU", User.class).
            setParameter("usernameU",username).setParameter("passwordU",password).getSingleResultOrNull();
            logger.info(userFound);
            return userFound;
        }
    }

    public List<User> findAll() {
        logger.traceEntry("Finding all the users");
        try( Session session=HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from User", User.class).getResultList();
        }
    }

    @Override
    public User delete(Long aLong) {
        return null;
    }

    @Override
    public User update(User entity) {
        return null;
    }

    @Override
    public User save(User entity) {
        logger.traceEntry("Saving user {}", entity);
        HibernateUtils.getSessionFactory().inTransaction(session -> session.persist(entity));
        logger.info("Saved user  succesfully {}", entity);
        return  entity;
    }


}
