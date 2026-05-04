    package jsonprotocol;

    import domain.Competition;
    import dto.CompetitionDTO;
    import dto.ParticipantDTO;
    import dto.UserDTO;

    import java.io.Serializable;

    public class Request implements Serializable {
        private RequestType type;
        private UserDTO user;
        private ParticipantDTO participant;
        private CompetitionDTO competition;
        private String name;

        public Request(){}
        public RequestType getType() {
            return type;
        }

        public void setType(RequestType type) {
            this.type = type;
        }

        public UserDTO getUser() {
            return user;
        }

        public void setUser(UserDTO user) {
            this.user = user;
        }

        public ParticipantDTO getParticipant() {
            return participant;
        }
        public void setParticipant(ParticipantDTO participant) {
            this.participant = participant;
        }
        public CompetitionDTO getCompetition() {
            return competition;
        }
        public void setCompetition(CompetitionDTO competition) {
            this.competition = competition;
        }

        public String getName() {
            return name;
        }
        public void setName(String name) {
            this.name = name;
        }


        @Override
        public String toString() {
            return "Request [Type=" + type + (user != null ? ", User=" + user.getUsername() : "") + "]";    }
    }
