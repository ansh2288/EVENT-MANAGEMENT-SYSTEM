public class TestDB {
    public static void main(String[] args) {

        ParticipantDAO.addParticipant(
            new Participant(0, "Ansh", 1)
        );

        ParticipantDAO.showParticipantsWithEvents();
    }
}