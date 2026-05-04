package service;

import domain.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import repository.IRepositoryUser;
import repository.RepositoryUser;
import util.PasswordEncoder;

import java.util.Optional;

public class ServiceAuth {
    private final IRepositoryUser serviceUser;
    private static final Logger logger= LogManager.getLogger();
    public ServiceAuth(IRepositoryUser serviceUser) {
        this.serviceUser = serviceUser;
    }

    public Optional<User> login(String username, String plainPassword) {
        logger.info(username);
        logger.info(plainPassword);
        if (username == null || username.isEmpty() || plainPassword == null || plainPassword.isEmpty()) {
            return Optional.empty();
        }
        Iterable<User> users = serviceUser.findAll();
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(PasswordEncoder.encode(plainPassword))) {
                logger.info("User was found!");
                return Optional.of(user);
            }

        }
        return Optional.empty();
    }

    public void register(String username, String rawPassword, String city) {
        String encodedPassword = PasswordEncoder.encode(rawPassword);

        User newUser = new User(username, encodedPassword, city);
        serviceUser.save(newUser);
    }
}
