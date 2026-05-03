import java.sql.*;
import java.util.*;

public class EventDAO {

    // 🔹 ADD EVENT
    public static void addEvent(Event event) {
        try {
            Connection con = DBConnection.getConnection();

            String query = "INSERT INTO events(name, date) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, event.getName());
            ps.setString(2, event.getDate());

            ps.executeUpdate();

            System.out.println("Event added");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔹 GET ALL EVENTS
    public static List<Event> getEvents() {
        List<Event> list = new ArrayList<>();

        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery("SELECT * FROM events");

            while (rs.next()) {
                list.add(new Event(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("date")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // 🔹 UPDATE EVENT
    public static void updateEvent(int id, String name, String date) {
        try {
            Connection con = DBConnection.getConnection();

            String query = "UPDATE events SET name=?, date=? WHERE id=?";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, name);
            ps.setString(2, date);
            ps.setInt(3, id);

            ps.executeUpdate();

            System.out.println("Event updated");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔹 DELETE EVENT
    public static void deleteEvent(int id) {
        try {
            Connection con = DBConnection.getConnection();

            String query = "DELETE FROM events WHERE id=?";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, id);

            ps.executeUpdate();

            System.out.println("Event deleted");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}