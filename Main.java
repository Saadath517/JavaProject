import javax.swing.*;

/** Entry point of the Timetable Management System. */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new TimetableGUI().setVisible(true));
    }
}