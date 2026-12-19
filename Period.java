/**
 * Model class: represents one period (slot) in a day's timetable.
 */
public class Period {
    private final int number;
    private final String time;
    private String subject;
    private String faculty;
    private String room;

    public Period(int number, String time, String subject, String faculty, String room) {
        this.number = number;
        this.time = time;
        this.subject = subject;
        this.faculty = faculty;
        this.room = room;
    }

    public int getNumber() {
        return number;
    }

    public String getTime() {
        return time;
    }

    public String getSubject() {
        return subject;
    }

    public String getFaculty() {
        return faculty;
    }

    public String getRoom() {
        return room;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public boolean isBreak() {
        return subject.equalsIgnoreCase("LUNCH BREAK");
    }
}