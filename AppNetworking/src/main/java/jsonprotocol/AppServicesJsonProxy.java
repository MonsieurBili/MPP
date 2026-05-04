package jsonprotocol;

import com.google.gson.Gson;
import domain.Competition;
import domain.Participant;
import domain.User;
import dto.CompetitionDTO;
import dto.DTOUtils;
import dto.ParticipantDTO;
import observer.observer.Observer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.IServices;
import org.example.SwimObserver;
import util.PasswordEncoder;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDate;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class AppServicesJsonProxy implements IServices {
    private String host;
    private int port;

    private SwimObserver client;
    private BufferedReader input;
    private PrintWriter output;
    private Gson gson;
    private Socket connection;

    private BlockingQueue<Response> qresponses;
    private volatile boolean finished;

    private static Logger logger = LogManager.getLogger(AppServicesJsonProxy.class);

    public AppServicesJsonProxy(String host, int port) {
        this.host = host;
        this.port = port;
        qresponses = new LinkedBlockingQueue<Response>();
    }
    private void startReader(){
        Thread tw=new Thread(new ReaderThread());
        tw.start();
    }

    private synchronized void initializeConnection(){
        try{
            if (connection != null && connection.isConnected() && !connection.isClosed() && input != null && output != null) {
                return;
            }
            gson= new Gson();
            connection = new Socket(host,port);
            output =new PrintWriter(connection.getOutputStream());
            output.flush();
            input = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            finished = false;
            startReader();
        }catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
    }


    private boolean isUpdate(Response response){
        return response.getType()==ResponseType.UPDATE ;
    }

    private void handleUpdate(Response response) {
        if (response.getType() == ResponseType.UPDATE) {
            if (client == null || response.getCompetition() == null) {
                return;
            }
            Competition comp = DTOUtils.getFromDTO(response.getCompetition());
            try {
                client.updateCompetitions(comp);
            } catch (Exception e) {
                logger.error(e);
            }
        }
    }


    private class ReaderThread implements Runnable {
        public void run() {
            while (!finished) {
                try {
                    String responseLine = input.readLine();
                    if (responseLine == null) {
                        finished = true;
                        break;
                    }
                    logger.debug("response received {}", responseLine);
                    Response response = gson.fromJson(responseLine, Response.class);
                    if (response == null) {
                        continue;
                    }
                    if (isUpdate(response)) {
                        handleUpdate(response);
                    } else {

                        try {
                            qresponses.put(response);
                        } catch (InterruptedException e) {
                            logger.error(e);
                            logger.error(e.getStackTrace());
                        }
                    }
                } catch (IOException e) {
                    logger.error("Reading error " + e);
                    finished = true;
                }
            }
        }
    }



    private void sendRequest(Request request)throws RuntimeException {
        String reqLine=gson.toJson(request);
        try {
            output.println(reqLine);
            output.flush();
        } catch (Exception e) {
            throw new RuntimeException("Error sending object "+e);
        }

    }

    private Response readResponse() throws RuntimeException {
        Response response=null;
        try{

            response=qresponses.take();

        } catch (InterruptedException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
        return response;
    }

    private void closeConnection() {
        finished=true;
        try {
            input.close();
            output.close();
            connection.close();
            client=null;
        } catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }

    }
    @Override
    public User login(String username,String password, SwimObserver client) throws RuntimeException {
        logger.info("login proxy called");
        initializeConnection();
        User user = new User(username, password,"");
        Request req =JsonProtocolUtils.createLoginRequest(user);
        sendRequest(req);
        Response response=readResponse();
        if (response.getType()== ResponseType.OK){
            this.client =client;
            return user;
        }
        if (response.getType()== ResponseType.ERROR){
            String err=response.getErrorMessage();;
            closeConnection();
            throw new RuntimeException(err);
        }
        return null;
    }



    @Override
    public void logout(User user, SwimObserver client) throws RuntimeException {

    }

    @Override
    public void register(User user) throws RuntimeException {
        logger.info("register proxy called for user {}", user.getUsername());
        initializeConnection();
        Request req = JsonProtocolUtils.createRegisterRequest(user);
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR) {
            String err = response.getErrorMessage();
            logger.error("Error from server during register: " + err);
            throw new RuntimeException(err);
        }
    }

    @Override
    public Iterable<Competition> findAllCompetitions() throws RuntimeException {
        logger.info("findAllCompetitions proxy called");
        initializeConnection();
        Request req = JsonProtocolUtils.createFindAllCompetitionsRequest();
        sendRequest(req);
        Response response=readResponse();
        if (response.getType() == ResponseType.ERROR) {
            String err = response.getErrorMessage();
            logger.error("Error from server: " + err);
            throw new RuntimeException(err);
        }
        CompetitionDTO[] dtos = response.getCompetitionDTOS();
        System.out.println(dtos.length);
        logger.info("findAllCompetitions response received and succeded");
        return DTOUtils.getFromDTO(dtos);
    }

    @Override
    public void enroll(String name, LocalDate birthDate, Long competitionId) throws RuntimeException {
        logger.info("Enroll proxy called for participant: " + name + " at competition: " + competitionId);
        initializeConnection();

        Request req = JsonProtocolUtils.createEnrollRequest(name, birthDate, competitionId);
        sendRequest(req);
        Response response = readResponse();

        if (response.getType() == ResponseType.ERROR) {
            String err = response.getErrorMessage();
            logger.error("Error from server during enrollment: " + err);
            throw new RuntimeException(err);
        }
        logger.info("Enrollment response received and succeeded for " + name);
    }

//    @Override
//    public void enroll(Long partId, Long compId) throws RuntimeException {
//        logger.info("enroll proxy called");
//        initializeConnection();
//        Request req = JsonProtocolUtils.createEnrollRequest(partId,compId);
//        sendRequest(req);
//        Response response=readResponse();
//        if (response.getType() == ResponseType.ERROR) {
//            String err = response.getErrorMessage();
//            logger.error("Error from server while trying to enroll: " + err);
//            throw new RuntimeException(err);
//        }
//        logger.info("enroll response received and succeded");
//    }

    @Override
    public void unroll(Long partId, Long compId) throws RuntimeException {
        logger.info("unroll proxy called");
        initializeConnection();
        Request req = JsonProtocolUtils.createUnrollRequest(partId,compId);
        sendRequest(req);
        Response response=readResponse();
        if (response.getType() == ResponseType.ERROR) {
            String err = response.getErrorMessage();
            logger.error("Error from server while trying to unroll: " + err);
            throw new RuntimeException(err);
        }
        logger.info("unroll response received and succeded");
    }

    @Override
    public Iterable<Participant> findAllParticipants() throws RuntimeException {
        logger.info("findAllParticipants proxy called");
        initializeConnection();
        Request req = JsonProtocolUtils.createFindAllParticipantsRequest();
        sendRequest(req);
        Response response=readResponse();
        if (response.getType() == ResponseType.ERROR) {
            String err = response.getErrorMessage();
            logger.error("Error from server while searching all participants: " + err);
            throw new RuntimeException(err);
        }
        ParticipantDTO[] dtos = response.getParticipantDTOS();
        System.out.println(dtos.length);
        logger.info("findAllParticipants response received and succeded");
        return DTOUtils.getFromDTO(dtos);
    }

    @Override
    public Participant findParticipantByName(String name) throws RuntimeException {
        logger.info("findParticipantByName proxy called for: " + name);
        initializeConnection();

        Request req = JsonProtocolUtils.createFindParticipantByNameRequest(name);
        sendRequest(req);
        Response response = readResponse();

        if (response.getType() == ResponseType.ERROR) {
            String err = response.getErrorMessage();
            logger.error("Error from server while trying to find participant: " + err);
            throw new RuntimeException(err);
        }

        ParticipantDTO dto = response.getParticipant();
        if (dto == null) {
            logger.info("findParticipantByName: No participant found with name " + name);
            return null;
        }

        logger.info("findParticipantByName response received and succeeded for: " + dto.getName());
        return DTOUtils.getFromDTO(dto);
    }
}
