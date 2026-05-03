import javax.swing.*;

public class MainDashboard extends JFrame {

    public MainDashboard() {
        setTitle("Event Management System");
        setSize(400, 300);
        setLayout(null);

        JButton createBtn = new JButton("Create Event");
        createBtn.setBounds(100, 50, 200, 30);

        JButton registerBtn = new JButton("Register Participant");
        registerBtn.setBounds(100, 100, 200, 30);

        JButton viewBtn = new JButton("View Events");
        viewBtn.setBounds(100, 150, 200, 30);

        add(createBtn);
        add(registerBtn);
        add(viewBtn);

        createBtn.addActionListener(e -> new CreateEventForm());
        registerBtn.addActionListener(e -> new RegisterParticipantForm());
        viewBtn.addActionListener(e -> new ViewEvents());

        setVisible(true);
    }

    public static void main(String[] args) {
        new MainDashboard();
    }
}