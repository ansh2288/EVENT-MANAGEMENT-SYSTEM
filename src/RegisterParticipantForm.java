import javax.swing.*;
import java.awt.*;

public class RegisterParticipantForm extends JFrame {

    JTextField nameField, eventIdField;
    JButton registerBtn;

    public RegisterParticipantForm() {
        setTitle("Register Participant");
        setSize(300, 200);
        setLayout(new FlowLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        add(new JLabel("Participant Name:"));
        nameField = new JTextField(15);
        add(nameField);

        add(new JLabel("Event ID:"));
        eventIdField = new JTextField(5);
        add(eventIdField);

        registerBtn = new JButton("Register");
        add(registerBtn);

        // 🔥 FIXED BUTTON LOGIC
        registerBtn.addActionListener(e -> {
            String name = nameField.getText();
            int eventId = Integer.parseInt(eventIdField.getText());

            // ✅ Correct method + constructor
            Participant p = new Participant(name, eventId);
            ParticipantDAO.addParticipant(p);

            JOptionPane.showMessageDialog(this, "Registered!");

            nameField.setText("");
            eventIdField.setText("");
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new RegisterParticipantForm();
    }
}