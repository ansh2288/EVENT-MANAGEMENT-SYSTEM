import java.sql.*;

public class ParticipantDAO {

    // 🔹 Add Participant
    public static void addParticipant(Participant p) {
        try {
            Connection con = DBConnection.getConnection();

            String query = "INSERT INTO participants(name, event_id) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, p.getName());
            ps.setInt(2, p.getEventId());

            ps.executeUpdate();

            System.out.println("Participant added SUCCESS");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔥 Get Participants with Event Names (for console use)
    public static void showParticipantsWithEvents() {
        try {
            Connection con = DBConnection.getConnection();

            String query =
                "SELECT p.id, p.name, e.name AS event_name " +
                "FROM participants p " +
                "JOIN events e ON p.event_id = e.id";

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

            System.out.println("\nParticipants with Events:");

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String event = rs.getString("event_name");

                System.out.println(id + " | " + name + " -> " + event);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔥 Get Participants with Events (for GUI table)
    public static ResultSet getParticipantsWithEvents() {
        try {
            Connection con = DBConnection.getConnection();

            String query =
                "SELECT p.id, p.name, e.name AS event_name " +
                "FROM participants p " +
                "JOIN events e ON p.event_id = e.id";

            Statement st = con.createStatement();
            return st.executeQuery(query);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}