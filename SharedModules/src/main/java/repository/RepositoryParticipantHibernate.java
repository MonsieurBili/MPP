package repository;

import domain.Participant;
import domain.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import util.HibernateUtils;

import java.util.List;
import java.util.Objects;

public class RepositoryParticipantHibernate implements IRepositoryParticipant {
    private static final Logger logger = LogManager.getLogger(RepositoryUserHibernate.class);

    @Override
    public Participant save(Participant participant) {
        logger.traceEntry("Saving participant {}", participant);
        HibernateUtils.getSessionFactory().inTransaction(session -> session.persist(participant));
        logger.info("Saved participant  succesfully {}", participant);
        return  participant;
    }


    @Override
    public Participant findOneByName(String username) {
        try(Session session = HibernateUtils.getSessionFactory().openSession()) {
            Participant partFound =  session.createSelectionQuery("FROM Participant where name=:nameP", Participant.class).
                    setParameter("nameP",username).getSingleResultOrNull();
            logger.info(partFound);
            return partFound;
        }
    }

    @Override
    public Participant findOne(Long aLong) {
        return null;
    }

    @Override
    public List<Participant> findAll() {
        return List.of();
    }

    @Override
    public Participant delete(Long aLong) {
        return null;
    }

    @Override
    public Participant update(Participant participant) {
        logger.traceEntry("Updating participant {}", participant);
        HibernateUtils.getSessionFactory().inTransaction(session -> {
            if(Objects.isNull(session.find(Participant.class, participant.getId()))) {
                logger.info("Updating participant {}", participant);
                session.merge(participant);
                session.flush();
            }
        });
        return   participant;

    }
}
