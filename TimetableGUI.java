import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Frontend: Java Swing window to select department, semester and day,
 * then display (and optionally edit) the corresponding timetable.
 */
public class TimetableGUI extends JFrame {

    private final TimetableService service = new TimetableService();
    private final JComboBox<String> deptBox = new JComboBox<>(TimetableService.DEPARTMENTS);
    private final JComboBox<String> semBox = new JComboBox<>(TimetableService.SEMESTERS);
    private final JComboBox<String> dayBox = new JComboBox<>(TimetableService.DAYS);
    private final JLabel heading = new JLabel("Select options and click Show Timetable", SwingConstants.CENTER);
    private final JLabel status = new JLabel(" ");
    private final String[] cols = { "Period", "Time", "Subject", "Faculty", "Room" };
    private List<Period> current = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return col >= 2 && row < current.size() && !current.get(row).isBreak();
        }
    };
    private final JTable table = new JTable(model);

    public TimetableGUI() {
        super("Timetable Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- Title ---
        JLabel title = new JLabel("Timetable Management System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setOpaque(true);
        title.setBackground(new Color(33, 64, 120));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        // --- Selection panel ---
        JPanel select = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        select.add(new JLabel("Department:"));
        select.add(deptBox);
        select.add(new JLabel("Semester:"));
        select.add(semBox);
        select.add(new JLabel("Day:"));
        select.add(dayBox);
        JButton showBtn = new JButton("Show Timetable");
        select.add(showBtn);

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.NORTH);
        top.add(select, BorderLayout.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 15));
        top.add(heading, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // --- Table ---
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                boolean brk = row < current.size() && current.get(row).isBreak();
                if (!sel)
                    c.setBackground(brk ? new Color(255, 236, 179)
                            : row % 2 == 0 ? Color.WHITE : new Color(235, 241, 250));
                return c;
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        add(scroll, BorderLayout.CENTER);

        // --- Bottom buttons ---
        JButton saveBtn = new JButton("Save Changes");
        JButton resetBtn = new JButton("Reset to Default");
        JButton clearBtn = new JButton("Clear");
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        btns.add(saveBtn);
        btns.add(resetBtn);
        btns.add(clearBtn);
        bottom.add(btns, BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        bottom.add(status, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        // --- Actions ---
        showBtn.addActionListener(e -> showTimetable());
        saveBtn.addActionListener(e -> saveChanges());
        resetBtn.addActionListener(e -> {
            if (current.isEmpty())
                return;
            current = service.resetTimetable(dept(), sem(), day());
            fillTable();
            status.setText("Timetable reset to default.");
        });
        clearBtn.addActionListener(e -> {
            current = new ArrayList<>();
            model.setRowCount(0);
            heading.setText("Select options and click Show Timetable");
            status.setText(" ");
        });
    }

    private String dept() {
        return (String) deptBox.getSelectedItem();
    }

    private String sem() {
        return (String) semBox.getSelectedItem();
    }

    private String day() {
        return (String) dayBox.getSelectedItem();
    }

    private void showTimetable() {
        try {
            current = service.getTimetable(dept(), sem(), day());
            fillTable();
            status.setText("Showing " + current.size() + " periods. Double-click Subject, Faculty or Room to edit.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillTable() {
        model.setRowCount(0);
        for (Period p : current)
            model.addRow(new Object[] { p.getNumber(), p.getTime(), p.getSubject(), p.getFaculty(), p.getRoom() });
        heading.setText(dept() + "  |  " + sem() + "  |  " + day());
    }

    private void saveChanges() {
        if (current.isEmpty()) {
            status.setText("Nothing to save. Show a timetable first.");
            return;
        }
        if (table.isEditing())
            table.getCellEditor().stopCellEditing();
        for (int r = 0; r < current.size(); r++) {
            Period p = current.get(r);
            String subj = String.valueOf(model.getValueAt(r, 2)).trim();
            if (subj.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Subject cannot be empty (period " + p.getNumber() + ").",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            p.setSubject(subj);
            p.setFaculty(String.valueOf(model.getValueAt(r, 3)).trim());
            p.setRoom(String.valueOf(model.getValueAt(r, 4)).trim());
        }
        service.saveTimetable(dept(), sem(), day(), current);
        status.setText("Changes saved for " + dept() + ", " + sem() + ", " + day() + ".");
    }
}