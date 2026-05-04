package jsonprotocol;

import com.google.gson.Gson;
import domain.Competition;
import domain.Participant;
import domain.User;
import dto.CompetitionDTO;
import dto.DTOUtils;
import dto.ParticipantDTO;
import dto.UserDTO;
import observer.observer.Observer;
import observer.observer.event.ChangeEvent;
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

public class AppServicesJsonWorker implements  Runnable, SwimObserver {
    private IServices server;
    private Socket connection;

    private BufferedReader input;
    private PrintWriter output;
    private Gson gsonFormatter;
    private volatile boolean connected;

    private static Logger logger = LogManager.getLogger(AppServicesJsonWorker.class);


    public AppServicesJsonWorker(IServices server, Socket connection) {
        this.server = server;
        this.connection = connection;
        gsonFormatter=new Gson();
        try{
            output=new PrintWriter(connection.getOutputStream());
            input=new BufferedReader(new InputStreamReader(connection.getInputStream()));
            connected=true;
        } catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
    }

    public void run() {
        while(connected){
            try {
                String requestLine=input.readLine();
                Request request=gsonFormatter.fromJson(requestLine, Request.class);
                Response response=handleRequest(request);
                if (response!=null){
                    sendResponse(response);
                }
            } catch (IOException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }
        try {
            input.close();
            output.close();
            connection.close();
        } catch (IOException e) {
            logger.error("Error "+e);
        }
    }

    private static Response okResponse=JsonProtocolUtils.createOkResponse();

    private Response handleRequest(Request request) {
        Response response = null;
        if (request.getType() == RequestType.LOGIN) {
            logger.debug("Login request ...{}" + request.getUser());
            UserDTO udto = request.getUser();
            User user = DTOUtils.getFromDTO(udto);
            try {
                server.login(user.getUsername(), user.getPassword(), this);
                return okResponse;
            } catch (Exception e) {
                connected = false;
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
        if (request.getType() == RequestType.REGISTER) {
            logger.debug("Register request ...{}" + request.getUser());
            UserDTO udto = request.getUser();
            User user = DTOUtils.getFromDTO(udto);
            try {
                server.register(user);
                return okResponse;
            } catch (Exception e) {
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
        if (request.getType() == RequestType.GET_COMPETITIONS) {
            logger.debug("Get competitions request ...");
            try {
                Iterable<Competition> competitions = server.findAllCompetitions();
                CompetitionDTO[] dtos = DTOUtils.getDTO(competitions);
                return JsonProtocolUtils.createGetCompetitionsResponse(dtos);
            } catch (Exception e) {
                connected = false;
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }

        if (request.getType() == RequestType.GET_PARTICIPANTS) {
            logger.debug("Get participants request ...");
            try {
                Iterable<Participant> participants = server.findAllParticipants();
                ParticipantDTO[] participantDTOS = DTOUtils.getDTOPart(participants);
                return JsonProtocolUtils.createGetParticipantsResponse(participantDTOS);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        if (request.getType() == RequestType.UNROLL) {
            logger.debug("Unroll request ...");
            try {
                server.unroll(request.getParticipant().getId(), request.getCompetition().getId());
                return JsonProtocolUtils.createUnrollResponse(request.getParticipant().getId(), request.getCompetition().getId());
            } catch (Exception e) {
                logger.error(e);
                throw new RuntimeException(e);
            }
        }
        if (request.getType() == RequestType.ENROLL) {
            logger.info("Enrollment request received in Worker...");
            try {
                ParticipantDTO pDto = request.getParticipant();
                CompetitionDTO cDto = request.getCompetition();
                String name = pDto.getName();
                LocalDate birthDate = LocalDate.parse(pDto.getBirthdate());
                Long compId = cDto.getId();
                server.enroll(name, birthDate, compId);
                return JsonProtocolUtils.createOkResponse();

            } catch (Exception e) {
                logger.error("Error during enrollment processing in Worker: " + e.getMessage());
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
        if (request.getType() == RequestType.FIND_PART_NAME) {
            logger.debug("Find part name request ...");
            try {
                String name = request.getName();
                Participant participant = server.findParticipantByName(name);
                ParticipantDTO participantDTO = (participant != null) ? DTOUtils.getDTO(participant) : null;
                return JsonProtocolUtils.createFindParticipantByNameResponse(participantDTO);

            } catch (Exception e) {
                logger.error("Error finding participant by name", e);
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }

        return response;
    }


    private void sendResponse(Response response) throws IOException{
        String responseLine=gsonFormatter.toJson(response);
        logger.debug("sending response "+responseLine);
        synchronized (output) {
            output.println(responseLine);
            output.flush();
        }
    }

    @Override
    public void updateCompetitions(Competition competition) throws Exception {
        Response resp = JsonProtocolUtils.createUpdateResponse(DTOUtils.getDTO(competition));
        try {
            sendResponse(resp);
            logger.info("Update response sent to client");
        } catch (IOException e) {
            throw new Exception("Error sending update: " + e);
        }
    }
}
