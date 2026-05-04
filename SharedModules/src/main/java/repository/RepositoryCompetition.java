package repository;

import domain.Competition;
import domain.Participant;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import util.JDBCUtils;
import util.Style;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RepositoryCompetition implements IRepositoryCompetition {

    private JDBCUtils dbUtils;
    private static final Logger logger = LogManager.getLogger();

    public RepositoryCompetition(JDBCUtils dbUtils) {
        this.dbUtils = dbUtils;
        logger.info("RepositoryCompetition created");
    }

    @Override
    public Competition findOne(Long id) {
        logger.traceEntry("Finding competition by id {}", id);
        Connection conn = dbUtils.getConnection();
        try (PreparedStatement preStmt = conn.prepareStatement("select * from Competitions where ID = ?")) {
            preStmt.setInt(1, id.intValue());
            try (ResultSet rs = preStmt.executeQuery()) {
                while (rs.next()) {
                    Competition competition = new Competition();
                    competition.setId(rs.getLong("id"));
                    competition.setLength(rs.getInt("length"));
                    competition.setStyle(Style.valueOf(rs.getString("style")));
                    List<Participant> participants = new ArrayList<>();
                    competition.setParticipantList(findAllParticipants(competition.getId()));
                    conn.close();
                    logger.trace("Found competition {}", competition);
                    return competition;
                }
            } catch (SQLException e) {
                logger.error("Error while finding participant by name none found {}", e.getMessage());
                System.err.println(e.getMessage());
            }
        } catch (SQLException e) {
            logger.error("Error while trying to load the competition {}", e.getMessage());
        }
        return null;
    }

    public List<Participant> findAllParticipants(Long id) {
        logger.traceEntry("Finding all the participantions of  competition with id: {}", id);
        Connection conn = dbUtils.getConnection();
        List<Participant> participants = new ArrayList<>();
        try (PreparedStatement preStmt = conn.prepareStatement("select p.ID,p.Name,p.birthdate,p.competitionCount from Participants p join Comp_Part cp on cp.Participant_Id = p.Id where cp.Competition_ID = ?")) {
            preStmt.setInt(1, id.intValue());
            try (ResultSet rs = preStmt.executeQuery()) {
                while (rs.next()) {
                    Participant participant = new Participant();
                    participant.setName(rs.getString("name"));
                    String dateStr = rs.getString("birthdate");
                    if (dateStr != null) {
                        participant.setBirthdate(LocalDate.parse(dateStr));
                    }
                    participant.setCompetitionCount(rs.getInt("competitionCount"));
                    participant.setId(rs.getLong("ID"));
                    participants.add(participant);
                }
                logger.trace("Found all the participant {}", participants);
                return participants;
            } catch (SQLException e) {
                logger.error("Error while finding all the participant for a competition {}", e.getMessage());
                System.err.println(e.getMessage());
            }
        } catch (SQLException e) {
            logger.error("Error while finding all the participant for a competition {}", e.getMessage());
            System.err.println(e.getMessage());
        }
        return null;
    }

    @Override
    public List<Competition> findAll() {
        logger.traceEntry("Finding all competitions");
        Connection conn = dbUtils.getConnection();
        List<Competition> competitions = new ArrayList<>();

        String sql = "select * from Competitions";

        try (PreparedStatement preStmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = preStmt.executeQuery()) {
                while (rs.next()) {
                    Competition competition = new Competition();
                    competition.setId(rs.getLong("id"));
                    competition.setLength(rs.getInt("length"));

                    String styleStr = rs.getString("style");
                    if (styleStr != null) {
                        competition.setStyle(Style.valueOf(styleStr));
                    }

                    competition.setParticipantList(findAllParticipants(competition.getId()));

                    competitions.add(competition);
                }
            }
        } catch (SQLException e) {
            logger.error("Error while finding all competitions: {}", e.getMessage());
            System.err.println("Error DB: " + e.getMessage());
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                logger.error("Error closing connection: {}", e.getMessage());
            }
        }

        logger.traceExit(competitions);
        return competitions;
    }


    @Override
    public Competition delete(Long aLong) {
        return null;
    }

    @Override
    public Competition update(Competition entity) {
        return null;
    }

    @Override
    public Competition save(Competition entity) {
        return null;
    }

    public void enroll(Long participantId, Long competitionId) {
        String sql = "INSERT INTO Comp_Part (Participant_Id, Competition_Id) VALUES (?, ?)";
        try (Connection conn = dbUtils.getConnection();
             PreparedStatement preStmt = conn.prepareStatement(sql)) {
            preStmt.setLong(1, participantId);
            preStmt.setLong(2, competitionId);
            preStmt.executeUpdate();

        } catch (SQLException e) {
            logger.error("Enrollment failed", e);
        }
    }

    public void unroll(Long participantId, Long competitionId) {
        logger.traceEntry("Removing participant {} from competition {}", participantId, competitionId);
        String sql = "DELETE FROM Comp_Part WHERE Participant_Id = ? AND Competition_ID = ?";

        try (Connection conn = dbUtils.getConnection();
             PreparedStatement preStmt = conn.prepareStatement(sql)) {

            preStmt.setLong(1, participantId);
            preStmt.setLong(2, competitionId);

            int rowsAffected = preStmt.executeUpdate();

            if (rowsAffected > 0) {
                logger.info("Successfully unrolled participant {} from competition {}", participantId, competitionId);
            } else {
                logger.warn("No such enrollment found to delete.");
            }
        } catch (SQLException e) {
            logger.error("Error during unroll operation", e);
        }
    }
}
