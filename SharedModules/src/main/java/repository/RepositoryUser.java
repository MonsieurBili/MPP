package repository;

import domain.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import util.JDBCUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RepositoryUser implements IRepositoryUser {
    private JDBCUtils dbUtils;
    private static final Logger logger = LogManager.getLogger();

    public RepositoryUser(JDBCUtils dbUtils) {
        this.dbUtils = dbUtils;
        logger.info("RepositoryUser created");
    }

    @Override
    public User findOne(Long aLong) {
        return null;
    }

    @Override
    public User findBy(String username, String password) {
        logger.traceEntry("Finding by username and password: {} {}", username,password);
        Connection conn = dbUtils.getConnection();
        User userFound = null;

        String query = "SELECT * FROM Users WHERE username = ? AND password = ?";

        try (PreparedStatement preStmt = conn.prepareStatement(query)) {
            preStmt.setString(1, username);
            preStmt.setString(2, password);

            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    Long id = result.getLong("id");
                    String dbUsername = result.getString("username");
                    String dbPassword = result.getString("password");
                    String city = result.getString("city");

                    userFound = new User(dbUsername, dbPassword, city);
                    userFound.setId(id);
                    logger.info("User found: {}", userFound);
                }
            }
        } catch (SQLException e) {
            logger.error("Database error while finding user {}: {}", username, e.getMessage());
            System.err.println("Eroare DB: " + e);
        }

        logger.traceExit(userFound);
        if (userFound == null) {
            logger.info("User not found: {}", username);
        }
        return userFound;
    }

    public List<User> findAll() {
        logger.traceEntry("Finding all the users");
        Connection conn = dbUtils.getConnection();
        List<User> UsersFound = new ArrayList<>();
        try (PreparedStatement preStmt = conn.prepareStatement("select * from Users")) {
            try (ResultSet rs = preStmt.executeQuery()) {
                while (rs.next()) {
                    long id = rs.getInt("ID");
                    String username = rs.getString("username");
                    String password = rs.getString("password");
                    String city = rs.getString("city");
                    User user = new User(username, password, city);
                    user.setId(id);
                    UsersFound.add(user);

                }
            } catch (SQLException e) {
                logger.error("Error while fetching all the users", e.getMessage());
                System.err.println(e.getMessage());
            }
        } catch (SQLException e) {
            logger.error("Error while fetching all the users due to Connection", e.getMessage());
            System.err.println(e.getMessage());
        }

        return UsersFound;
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
        try (Connection conn = dbUtils.getConnection()) {
            try (PreparedStatement preStmt = conn.prepareStatement("insert into Users(username,password,city) values (?,?,?)")) {
                preStmt.setString(1, entity.getUsername());
                preStmt.setString(2, entity.getPassword());
                preStmt.setString(3, entity.getCity());
                int result = preStmt.executeUpdate();
                logger.trace("Saved {} instances", result);
                return entity;
            } catch (SQLException e) {
                logger.error("Error while saving user", e.getMessage());
            }
        } catch (SQLException e) {
            logger.error("Error while getting connection for saving user", e.getMessage());
        }
        return null;
    }

}
