import javax.swing.*;

public class CreateEventForm extends JFrame {

    public CreateEventForm() {
        setTitle("Create Event");
        setSize(300, 200);
        setLayout(null);

        JTextField name = new JTextField();
        JTextField date = new JTextField();

        JButton submit = new JButton("Add Event");

        name.setBounds(50, 30, 200, 25);
        date.setBounds(50, 70, 200, 25);
        submit.setBounds(80, 110, 120, 30);

        add(name);
        add(date);
        add(submit);

        submit.addActionListener(e -> {
            EventDAO.addEvent(new Event(name.getText(), date.getText()));
            JOptionPane.showMessageDialog(this, "Event Added!");
        });

        setVisible(true);
    }
}