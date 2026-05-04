    package dto;

    import domain.Competition;
    import domain.Participant;
    import domain.User;
    import util.Style;

    import java.time.LocalDate;
    import java.util.ArrayList;
    import java.util.List;

    public class DTOUtils {

        public static User getFromDTO(UserDTO usdto) {
            User user = new User(usdto.getUsername(), usdto.getPassword(), usdto.getCity());
            user.setId(usdto.getId());
            return user;
        }

        public static UserDTO getDTO(User user) {
            return new UserDTO(user.getUsername(), user.getPassword(), user.getCity(), user.getId());
        }

        public static Competition getFromDTO(CompetitionDTO cdto) {
            List<ParticipantDTO> participants = cdto.getParticipants();
            List<Participant> participants1 = new ArrayList<>();
            if (participants != null)
            for (ParticipantDTO participant : participants) {
                participants1.add(getFromDTO(participant));
            }
            Competition comp = new Competition(cdto.getLength(), Style.valueOf(cdto.getStyle()));
            comp.setId(cdto.getId());
            comp.setParticipantList(participants1);
            return comp;
        }

        public static CompetitionDTO getDTO(Competition competition) {
            List<ParticipantDTO> participants = new ArrayList<>();
            for (Participant p : competition.getParticipantList())
            {
                participants.add(getDTO(p));
            }
            return new CompetitionDTO(competition.getId(), competition.getLength(), competition.getStyle().toString(),participants);
        }


        public static Participant getFromDTO(ParticipantDTO pdto) {
            Participant p = new Participant();
            p.setId(pdto.getId());
            p.setName(pdto.getName());
            if (pdto.getBirthdate() != null) {
                p.setBirthdate(LocalDate.parse(pdto.getBirthdate()));
            }
            p.setCompetitionCount(pdto.getCompetitionCount());
            return p;
        }

        public static ParticipantDTO getDTO(Participant participant) {
            String bdate = (participant.getBirthdate() != null) ? participant.getBirthdate().toString() : null;
            return new ParticipantDTO(participant.getId(), participant.getName(), bdate, participant.getCompetitionCount());
        }


        public static CompetitionDTO[] getDTO(Iterable<Competition> competitions) {
            List<CompetitionDTO> dtos = new ArrayList<>();
            for (Competition c : competitions) {
                dtos.add(getDTO(c));
            }
            return dtos.toArray(new CompetitionDTO[0]); // [cite: 148]
        }

        public static Iterable<Competition> getFromDTO(CompetitionDTO[] dtos) {
            List<Competition> competitions = new ArrayList<>();
            for (CompetitionDTO dto : dtos) {
                competitions.add(getFromDTO(dto));
            }
            return competitions;
        }

        public static ParticipantDTO[] getDTOPart(Iterable<Participant> participants) {
            List<ParticipantDTO> dtos = new ArrayList<>();
            for (Participant p : participants) {
                dtos.add(getDTO(p));
            }
            return dtos.toArray(new ParticipantDTO[0]);
        }


        public static Iterable<Participant> getFromDTO(ParticipantDTO[] dtos) {
            if (dtos == null) return new ArrayList<>();
            List<Participant> participants = new ArrayList<>();
            for (ParticipantDTO dto : dtos) {
                participants.add(getFromDTO(dto));
            }
            return participants;
        }


    }
