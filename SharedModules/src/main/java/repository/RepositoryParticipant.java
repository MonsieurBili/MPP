package repository;

import domain.Participant;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import util.JDBCUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class RepositoryParticipant implements IRepositoryParticipant {
    private JDBCUtils dbUtils;
    private static final Logger logger= LogManager.getLogger();

    public RepositoryParticipant(JDBCUtils dbUtils) {
        this.dbUtils=dbUtils;
        logger.info("RepositoryParticipant created");
    }


    @Override
    public Participant save(Participant participant)
    {
        logger.traceEntry("Saving participant {}",participant);
        Connection conn = dbUtils.getConnection();
        try(PreparedStatement preStmt = conn.prepareStatement("insert into Participants(name,birthdate,competitionCount) values (?,?,?)"))
        {
            preStmt.setString(1,participant.getName());
            preStmt.setString(2, participant.getBirthdate().toString());
            preStmt.setInt(3,participant.getCompetitionCount());
            int result = preStmt.executeUpdate();
            logger.trace("Saved {} instances",result);
            return participant;
        }
        catch (SQLException e)
        {
            logger.error("Error while saving participant {}",e.getMessage());
            System.err.println(e.getMessage());
        }
        return null;
    }

    public Participant findOneByName(String name) {
        logger.traceEntry("Finding participant by name {}", name);
        Connection conn = dbUtils.getConnection();
        try (PreparedStatement preStmt = conn.prepareStatement("select * from Participants where LOWER(name) = LOWER(?)")) {
            preStmt.setString(1,name);
            try (ResultSet rs = preStmt.executeQuery()) {
                while(rs.next()) {
                    Participant participant = new Participant();
                    participant.setName(rs.getString("name"));
                    participant.setBirthdate(rs.getObject("birthdate", LocalDate.class));
                    participant.setCompetitionCount(rs.getInt("competitionCount"));
                    participant.setId(rs.getLong("ID"));
                    logger.trace("Found participant {}", participant);
                    return participant;
                }
            } catch (SQLException e) {
                logger.error("Error while finding participant by name none found {}", e.getMessage());
                System.err.println(e.getMessage());
            }

        }catch (SQLException e)
        {
            logger.error("Error for SQL Statement for finding participant {}", e.getMessage());
            System.err.println(e.getMessage());
        }
        return null;
    }

    @Override
    public Participant update(Participant participant)
    {
        logger.traceEntry("Updating participant {}",participant);
        Connection conn = dbUtils.getConnection();
        try(PreparedStatement preStmt = conn.prepareStatement(
                "UPDATE Participants set name = ?, birthdate = ?, competitionCount = ? where id = ?"))
        {
            preStmt.setString(1,participant.getName());
            preStmt.setString(2, participant.getBirthdate().toString());
            preStmt.setInt(3, participant.getCompetitionCount());
            preStmt.setLong(4,participant.getId());
            preStmt.executeUpdate();
            logger.trace("Updated participant {}", participant);
        }
        catch (SQLException e)
        {
            logger.error("Error while updating participant {}",e.getMessage());
            System.err.println(e.getMessage());
        }

        return participant;
    }

    public Participant delete(Long id)
    {
        logger.traceEntry("Deleting participant {}",new Participant());
        return  new Participant();
    }

    public List<Participant>findAll()
    {
        return  this.findAll();
    }

    public Participant findOne(Long id)
    {
        return new Participant();
    }
}
