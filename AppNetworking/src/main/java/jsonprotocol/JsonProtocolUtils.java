package jsonprotocol;

import domain.Competition;
import domain.Participant;
import domain.User;
import dto.CompetitionDTO;
import dto.DTOUtils;
import dto.ParticipantDTO;
import util.Style;

import java.time.LocalDate;

public class JsonProtocolUtils {
    public static Request createLoginRequest(User user){
        Request req=new Request();
        req.setType(RequestType.LOGIN);
        req.setUser(DTOUtils.getDTO(user));
        return req;
    }

    public static Request createRegisterRequest(User user){
        Request req = new Request();
        req.setType(RequestType.REGISTER);
        req.setUser(DTOUtils.getDTO(user));
        return req;
    }
    public static Request createFindAllCompetitionsRequest(){
        Request req=new Request();
        req.setType(RequestType.GET_COMPETITIONS);
        return req;
    }
    public static Request createFindAllParticipantsRequest(){
        Request req=new Request();
        req.setType(RequestType.GET_PARTICIPANTS);
        return req;
    }

    public static Request createUnrollRequest(Long participantId, Long competitionId){
        Request req=new Request();
        ParticipantDTO part = new  ParticipantDTO();
        CompetitionDTO comp = new CompetitionDTO();
        comp.setId(competitionId);
        part.setId(participantId);
        req.setParticipant(part);
        req.setCompetition(comp);
        req.setType(RequestType.UNROLL);
        return req;
    }

    public static Request createFindParticipantByNameRequest(String name) {
        Request req = new Request();
        req.setType(RequestType.FIND_PART_NAME);
        req.setName(name);
        return req;
    }

    public static Request createEnrollRequest(String name, LocalDate birthDate, Long competitionId) {
        Request req = new Request();
        req.setType(RequestType.ENROLL);
        ParticipantDTO part = new ParticipantDTO();
        part.setName(name);
        part.setBirthdate(birthDate.toString());
        CompetitionDTO comp = new CompetitionDTO();
        comp.setId(competitionId);
        req.setParticipant(part);
        req.setCompetition(comp);
        return req;
    }






    public static Response createUpdateResponse(CompetitionDTO competitionDTO) {
        Response resp = new Response();
        resp.setType(ResponseType.UPDATE);
        resp.setCompetition(competitionDTO);
        return resp;
    }

    public static Response createOkResponse(){
        Response resp=new Response();
        resp.setType(ResponseType.OK);
        return resp;
    }
    public static Response createErrorResponse(String message){
        Response resp = new Response();
        resp.setType(ResponseType.ERROR);
        resp.setErrorMessage(message);
        return resp;
    }
    public static Response createGetCompetitionsResponse(CompetitionDTO[] competitions) {
        Response resp = new Response();
        resp.setType(ResponseType.OK);
        resp.setCompetitionDTOS(competitions);
        return resp;
    }

    public static Response createGetParticipantsResponse(ParticipantDTO[] participants) {
        Response resp = new Response();
        resp.setType(ResponseType.OK);
        resp.setParticipantDTOS(participants);
        return resp;
    }

    public static Response createUnrollResponse(Long participantId, Long competitionId){
        Response resp = new Response();
        resp.setType(ResponseType.OK);
        return resp;
    }

    public static Response createFindParticipantByNameResponse(ParticipantDTO participantDTO) {
        Response resp = new Response();
        resp.setType(ResponseType.GET_PART);
        resp.setParticipant(participantDTO);
        return resp;
    }

    public static Response createEnrollResponse(Long participantId, Long competitionId){
        Response resp = new Response();
        resp.setType(ResponseType.OK);
        return resp;
    }
}
