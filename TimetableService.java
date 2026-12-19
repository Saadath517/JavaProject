import java.util.*;

/**
 * Backend logic: stores, generates, retrieves and updates timetables
 * for every department / semester / day combination.
 */
public class TimetableService {

    public static final String[] DEPARTMENTS = {
            "Computer Science", "Electronics & Communication", "Mechanical", "Civil"
    };
    public static final String[] SEMESTERS = {
            "Semester 1", "Semester 2", "Semester 3", "Semester 4",
            "Semester 5", "Semester 6", "Semester 7", "Semester 8"
    };
    public static final String[] DAYS = {
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    };

    private static final String[] SLOTS = {
            "09:00 - 09:55", "09:55 - 10:50", "11:05 - 12:00", "12:00 - 12:55",
            "12:55 - 01:45", "01:45 - 02:40", "02:40 - 03:35"
    };

    private static final Map<String, String[]> SUBJECTS = new HashMap<>();
    private static final Map<String, String> DEPT_CODE = new HashMap<>();
    private static final String[] FACULTY = {
            "Dr. A. Sharma", "Prof. R. Iyer", "Dr. S. Nair", "Prof. K. Reddy",
            "Dr. M. Rao", "Prof. P. Menon", "Dr. V. Kulkarni", "Prof. N. Gupta"
    };

    static {
        SUBJECTS.put(DEPARTMENTS[0], new String[] { "Engineering Mathematics", "Programming in C",
                "Data Structures", "Java Programming", "Operating Systems", "DBMS", "Computer Networks",
                "Software Engineering", "Theory of Computation", "Compiler Design",
                "Machine Learning", "Cloud Computing" });
        SUBJECTS.put(DEPARTMENTS[1], new String[] { "Engineering Mathematics", "Basic Electronics",
                "Network Analysis", "Digital Electronics", "Signals & Systems", "Analog Circuits",
                "Microprocessors", "Control Systems", "Communication Systems", "VLSI Design",
                "Embedded Systems", "Wireless Networks" });
        SUBJECTS.put(DEPARTMENTS[2], new String[] { "Engineering Mathematics", "Engineering Drawing",
                "Engineering Mechanics", "Thermodynamics", "Fluid Mechanics", "Strength of Materials",
                "Manufacturing Processes", "Machine Design", "Heat Transfer", "CAD/CAM",
                "Automobile Engineering", "Robotics" });
        SUBJECTS.put(DEPARTMENTS[3], new String[] { "Engineering Mathematics", "Engineering Drawing",
                "Surveying", "Building Materials", "Structural Analysis", "Geotechnical Engineering",
                "Concrete Technology", "Transportation Engineering", "Hydraulics",
                "Environmental Engineering", "Steel Structures", "Construction Management" });
        DEPT_CODE.put(DEPARTMENTS[0], "CSE");
        DEPT_CODE.put(DEPARTMENTS[1], "ECE");
        DEPT_CODE.put(DEPARTMENTS[2], "ME");
        DEPT_CODE.put(DEPARTMENTS[3], "CV");
    }

    /** In-memory store: key = "dept|sem|day" */
    private final Map<String, List<Period>> store = new HashMap<>();

    private String key(String dept, String sem, String day) {
        return dept + "|" + sem + "|" + day;
    }

    /**
     * Returns the timetable for the selection, generating a default one on first
     * use.
     */
    public List<Period> getTimetable(String dept, String sem, String day) {
        if (dept == null || sem == null || day == null)
            throw new IllegalArgumentException("Department, semester and day are required.");
        return store.computeIfAbsent(key(dept, sem, day), k -> generate(dept, sem, day));
    }

    /** Saves edited periods back to the store. */
    public void saveTimetable(String dept, String sem, String day, List<Period> periods) {
        store.put(key(dept, sem, day), new ArrayList<>(periods));
    }

    /** Discards edits and regenerates the default timetable. */
    public List<Period> resetTimetable(String dept, String sem, String day) {
        store.remove(key(dept, sem, day));
        return getTimetable(dept, sem, day);
    }

    private List<Period> generate(String dept, String sem, String day) {
        String[] pool = SUBJECTS.get(dept);
        int s = Arrays.asList(SEMESTERS).indexOf(sem);
        int d = Arrays.asList(DAYS).indexOf(day);
        String room = DEPT_CODE.get(dept) + "-" + (100 * (s / 2 + 1) + s + 1);

        // 5 subjects for this semester, rotated by day so each day differs
        String[] subs = new String[5];
        for (int i = 0; i < 5; i++)
            subs[i] = pool[(s + i + (i > 2 ? s : 0)) % pool.length];

        List<Period> list = new ArrayList<>();
        int periods = day.equals("Saturday") ? 4 : SLOTS.length;
        for (int p = 0; p < periods; p++) {
            if (p == 4) {
                list.add(new Period(p + 1, SLOTS[p], "LUNCH BREAK", "-", "-"));
                continue;
            }
            int idx = (p + d) % subs.length;
            String subject = subs[idx];
            String r = room;
            if (p >= 5) {
                if (d % 2 == 0) {
                    subject = subject + " Lab";
                    r = DEPT_CODE.get(dept) + "-LAB" + (s % 3 + 1);
                } else if (p == 6) {
                    subject = "Library / Mentoring";
                    r = "Central Library";
                }
            }
            String faculty = subject.startsWith("Library") ? "Class Mentor"
                    : FACULTY[(Arrays.asList(pool).indexOf(subs[idx]) + s) % FACULTY.length];
            list.add(new Period(p + 1, SLOTS[p], subject, faculty, r));
        }
        return list;
    }
}