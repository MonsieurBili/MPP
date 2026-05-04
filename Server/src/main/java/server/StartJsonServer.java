package server;

import domain.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.IServices;
import org.example.ServicesImpl;
import repository.RepositoryCompetition;
import repository.RepositoryParticipant;
import repository.RepositoryUser;
import service.ServiceAuth;
import service.ServiceUser;
import util.JDBCUtils;
import utils.AbstractServer;
import utils.ServerConcurentJson;

import java.io.File;
import java.io.IOException;
import java.rmi.ServerException;
import java.util.Properties;

public class StartJsonServer {
    private static int defaultPort=55555;
    private static final Logger logger = LogManager.getLogger();

    public static void main(String[] args) {
        // UserRepository userRepo=new UserRepositoryMock();
        Properties serverProps=new Properties();
        try {
            serverProps.load(StartJsonServer.class.getResourceAsStream("/chatserver.properties"));
            logger.info("Server properties set. {} ", serverProps);
            //serverProps.list(System.out);
        } catch (IOException e) {
            logger.error("Cannot find chatserver.properties "+e);
            logger.debug("Looking for file in "+(new File(".")).getAbsolutePath());
            return;
        }

        int chatServerPort=defaultPort;
        JDBCUtils propRepo = new JDBCUtils(serverProps);
        RepositoryUser userRepository=new RepositoryUser(propRepo);
        RepositoryCompetition  competitionRepository=new RepositoryCompetition(propRepo);
        RepositoryParticipant  participantRepository=new RepositoryParticipant(propRepo);
        IServices services = new ServicesImpl(userRepository,participantRepository,competitionRepository);


        try {
            chatServerPort = Integer.parseInt(serverProps.getProperty("chat.server.port"));
        }catch (NumberFormatException nef){
            logger.error("Wrong  Port Number"+nef.getMessage());
            logger.debug("Using default port "+defaultPort);
        }
        logger.debug("Starting server on port: "+chatServerPort);
        AbstractServer server = new ServerConcurentJson(chatServerPort, services);
        try {
            server.start();
        } catch (utils.ServerException e) {
            logger.error("Error starting the server" + e.getMessage());
        }
    }
}
