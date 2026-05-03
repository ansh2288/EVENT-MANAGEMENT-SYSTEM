import javax.swing.*;
import java.util.List;

public class ViewEvents extends JFrame {

    public ViewEvents() {
        setTitle("Events");
        setSize(400, 300);

        JTextArea area = new JTextArea();
        List<Event> events = EventDAO.getEvents();

        for (Event e : events) {
            area.append("ID: " + e.getId() +
                        " | Name: " + e.getName() +
                        " | Date: " + e.getDate() + "\n");
        }

        add(new JScrollPane(area));
        setVisible(true);
    }
}