import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.ResultSet;
import java.util.List;

public class EventUI extends JFrame {

    // ── Colors ──────────────────────────────────────────────────────────────
    static final Color BG        = new Color(13, 17, 23);
    static final Color SURFACE   = new Color(22, 27, 34);
    static final Color CARD      = new Color(30, 37, 46);
    static final Color BORDER    = new Color(48, 54, 61);
    static final Color ACCENT    = new Color(88, 166, 255);
    static final Color ACCENT2   = new Color(63, 185, 80);
    static final Color DANGER    = new Color(248, 81, 73);
    static final Color WARNING   = new Color(227, 179, 65);
    static final Color TEXT      = new Color(230, 237, 243);
    static final Color TEXT_MUTED= new Color(125, 133, 144);
    static final Color ROW_ALT   = new Color(26, 32, 40);

    JTextField nameField, dateField, participantField;
    JTable eventTable, participantTable;
    DefaultTableModel eventModel, participantModel;
    JButton addBtn, updateBtn, deleteBtn, registerBtn, refreshBtn, clearBtn;
    JLabel statusLabel;

    public EventUI() {
        setTitle("Event Management System");
        setSize(1000, 720);
        setMinimumSize(new Dimension(860, 600));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setBackground(BG);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);
        setContentPane(root);

        root.add(buildHeader(),    BorderLayout.NORTH);
        root.add(buildCenter(),    BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        loadEvents();
        loadParticipants();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ── Header ───────────────────────────────────────────────────────────────
    JPanel buildHeader() {
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(SURFACE);
        hdr.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        JLabel title = new JLabel("⚡  Event Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT);

        JLabel sub = new JLabel("Manage events & participants");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(TEXT_MUTED);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.add(title);
        left.add(sub);

        refreshBtn = makeBtn("⟳  Refresh", ACCENT, BG);
        refreshBtn.addActionListener(e -> { loadEvents(); loadParticipants(); status("Refreshed!", ACCENT2); });

        hdr.add(left, BorderLayout.WEST);
        hdr.add(refreshBtn, BorderLayout.EAST);
        return hdr;
    }

    // ── Center split ─────────────────────────────────────────────────────────
    JPanel buildCenter() {
        JPanel center = new JPanel(new GridLayout(1, 2, 12, 0));
        center.setBackground(BG);
        center.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        center.add(buildEventsPanel());
        center.add(buildParticipantsPanel());
        return center;
    }

    // ── Events card ──────────────────────────────────────────────────────────
    JPanel buildEventsPanel() {
        JPanel card = card();
        card.setLayout(new BorderLayout(0, 12));

        // Title row
        JLabel lbl = sectionLabel("📅  Events");
        card.add(lbl, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx=0; gc.gridy=0; gc.weightx=0;
        form.add(label("Event Name"), gc);
        gc.gridx=1; gc.weightx=1;
        nameField = field(); form.add(nameField, gc);

        gc.gridx=0; gc.gridy=1; gc.weightx=0;
        form.add(label("Date (YYYY-MM-DD)"), gc);
        gc.gridx=1; gc.weightx=1;
        dateField = field(); form.add(dateField, gc);

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btns.setOpaque(false);
        addBtn    = makeBtn("＋ Add",    ACCENT2, BG);
        updateBtn = makeBtn("✎ Update",  WARNING, BG);
        deleteBtn = makeBtn("✕ Delete",  DANGER,  BG);
        clearBtn  = makeBtn("⊘ Clear",   TEXT_MUTED, BG);
        btns.add(addBtn); btns.add(updateBtn); btns.add(deleteBtn); btns.add(clearBtn);

        gc.gridx=0; gc.gridy=2; gc.gridwidth=2; gc.weightx=1;
        form.add(btns, gc);

        card.add(form, BorderLayout.NORTH);

        // Table
        String[] ecols = {"ID", "Event Name", "Date"};
        eventModel = new DefaultTableModel(ecols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        eventTable = styledTable(eventModel);
        eventTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        eventTable.getSelectionModel().addListSelectionListener(e -> {
            int row = eventTable.getSelectedRow();
            if (row != -1) {
                nameField.setText(eventModel.getValueAt(row,1).toString());
                dateField.setText(eventModel.getValueAt(row,2).toString());
            }
        });
        // Set column widths
        eventTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        eventTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        eventTable.getColumnModel().getColumn(2).setPreferredWidth(110);

        card.add(scrollPane(eventTable), BorderLayout.CENTER);

        // Wire buttons
        addBtn.addActionListener(e -> {
            String n = nameField.getText().trim(), d = dateField.getText().trim();
            if (n.isEmpty() || d.isEmpty()) { status("Fill in name & date!", DANGER); return; }
            EventDAO.addEvent(new Event(n, d));
            loadEvents(); clearFields(); status("Event added ✓", ACCENT2);
        });
        updateBtn.addActionListener(e -> {
            int row = eventTable.getSelectedRow();
            if (row == -1) { status("Select an event first", WARNING); return; }
            int id = (int) eventModel.getValueAt(row,0);
            EventDAO.updateEvent(id, nameField.getText(), dateField.getText());
            loadEvents(); status("Event updated ✓", WARNING);
        });
        deleteBtn.addActionListener(e -> {
            int row = eventTable.getSelectedRow();
            if (row == -1) { status("Select an event to delete", DANGER); return; }
            int id = (int) eventModel.getValueAt(row,0);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this event?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                EventDAO.deleteEvent(id);
                loadEvents(); loadParticipants(); clearFields();
                status("Event deleted", DANGER);
            }
        });
        clearBtn.addActionListener(e -> { clearFields(); eventTable.clearSelection(); });

        return card;
    }

    // ── Participants card ────────────────────────────────────────────────────
    JPanel buildParticipantsPanel() {
        JPanel card = card();
        card.setLayout(new BorderLayout(0, 12));

        card.add(sectionLabel("👥  Participants"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx=0; gc.gridy=0; gc.weightx=0;
        form.add(label("Participant Name"), gc);
        gc.gridx=1; gc.weightx=1;
        participantField = field(); form.add(participantField, gc);

        JLabel hint = new JLabel("← Select an event from the left first");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(TEXT_MUTED);
        gc.gridx=0; gc.gridy=1; gc.gridwidth=2;
        form.add(hint, gc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btns.setOpaque(false);
        registerBtn = makeBtn("＋ Register", ACCENT, BG);
        btns.add(registerBtn);
        gc.gridy=2; form.add(btns, gc);

        card.add(form, BorderLayout.NORTH);

        String[] pcols = {"ID", "Participant", "Event"};
        participantModel = new DefaultTableModel(pcols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        participantTable = styledTable(participantModel);
        participantTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        participantTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        participantTable.getColumnModel().getColumn(2).setPreferredWidth(150);

        card.add(scrollPane(participantTable), BorderLayout.CENTER);

        registerBtn.addActionListener(e -> {
            int row = eventTable.getSelectedRow();
            if (row == -1) { status("Select an event first!", WARNING); return; }
            String name = participantField.getText().trim();
            if (name.isEmpty()) { status("Enter participant name!", DANGER); return; }
            int eventId = (int) eventModel.getValueAt(row, 0);
            ParticipantDAO.addParticipant(new Participant(name, eventId));
            loadParticipants(); participantField.setText("");
            status("Participant registered ✓", ACCENT2);
        });

        return card;
    }

    // ── Status bar ───────────────────────────────────────────────────────────
    JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(SURFACE);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
            BorderFactory.createEmptyBorder(6, 16, 6, 16)
        ));
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_MUTED);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        return p;
    }

    JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l.setForeground(TEXT);
        l.setBorder(BorderFactory.createEmptyBorder(0,0,6,0));
        return l;
    }

    JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    JTextField field() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(SURFACE);
        f.setForeground(TEXT);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        f.setPreferredSize(new Dimension(160, 32));
        // Highlight border on focus
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT),
                    BorderFactory.createEmptyBorder(6,10,6,10)));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER),
                    BorderFactory.createEmptyBorder(6,10,6,10)));
            }
        });
        return f;
    }

    JButton makeBtn(String text, Color fg, Color bg) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(fg.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 30));
                } else {
                    g2.setColor(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 18));
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(fg);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(fg);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        return b;
    }

    JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 50));
                    c.setForeground(TEXT);
                } else {
                    c.setBackground(row % 2 == 0 ? CARD : ROW_ALT);
                    c.setForeground(TEXT);
                }
                if (c instanceof JLabel) ((JLabel)c).setBorder(BorderFactory.createEmptyBorder(0,10,0,10));
                return c;
            }
        };
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(34);
        t.setBackground(CARD);
        t.setForeground(TEXT);
        t.setGridColor(BORDER);
        t.setSelectionBackground(new Color(88,166,255,60));
        t.setSelectionForeground(TEXT);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFocusable(false);

        JTableHeader hdr = t.getTableHeader();
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 12));
        hdr.setBackground(SURFACE);
        hdr.setForeground(TEXT_MUTED);
        hdr.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER));
        hdr.setReorderingAllowed(false);
        ((DefaultTableCellRenderer)hdr.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        return t;
    }

    JScrollPane scrollPane(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBackground(CARD);
        sp.getViewport().setBackground(CARD);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getVerticalScrollBar().setBackground(SURFACE);
        return sp;
    }

    void status(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
        Timer timer = new Timer(3000, e -> {
            statusLabel.setText("Ready");
            statusLabel.setForeground(TEXT_MUTED);
        });
        timer.setRepeats(false);
        timer.start();
    }

    void clearFields() { nameField.setText(""); dateField.setText(""); }

    // ── Data loaders ─────────────────────────────────────────────────────────
    void loadEvents() {
        eventModel.setRowCount(0);
        for (Event e : EventDAO.getEvents())
            eventModel.addRow(new Object[]{ e.getId(), e.getName(), e.getDate() });
    }

    void loadParticipants() {
        participantModel.setRowCount(0);
        try {
            ResultSet rs = ParticipantDAO.getParticipantsWithEvents();
            while (rs.next())
                participantModel.addRow(new Object[]{
                    rs.getInt("id"), rs.getString("name"), rs.getString("event_name")
                });
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        // Force dark scroll bars where possible
        UIManager.put("ScrollBar.thumb", new Color(48,54,61));
        UIManager.put("ScrollBar.track", new Color(22,27,34));
        SwingUtilities.invokeLater(EventUI::new);
    }
}