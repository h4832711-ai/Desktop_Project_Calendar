package tests;
import date.Date;
import reminderModel.ReminderModel;
import java.nio.file.*;
import java.util.Hashtable;

// Update: Model integration tests contributed by G.
// Run in a separate JVM and an empty working directory.
public class ModelTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        System.out.println("PASS: " + message);
    }
    public static void main(String[] args) throws Exception {
        ReminderModel m = ReminderModel.getInstance();
        check(m == ReminderModel.getInstance(), "Singleton identity");
        int[] notifications = {0};
        m.addObserver((o, arg) -> notifications[0]++);
        Date d = new Date(28, 11, 2026);
        Path dir = Files.createTempDirectory("calendar-test");
        Path file = dir.resolve("test.ser");
        try {
            m.setFileName(file.toString());
            // Update: Verify Model-level input validation (R).
            boolean rejected = false;
            try { m.setReminder(d, "   "); }
            catch (IllegalArgumentException e) { rejected = true; }
            check(rejected && m.getReminderCount() == 0, "Reject empty reminder");
            m.setReminder(d, "Software Exam");
            check(m.getReminderCount() == 1 && notifications[0] == 1, "Add/count/observer");
            check(m.searchReminders("EXAM").containsKey(d), "Search");
            check(m.getAllReminders().size() == 1, "View all data");
            m.getCalendar().clear();
            check(m.getReminderCount() == 1, "Defensive copy");
            m.setImportant(d, true);
            m.WriteCalendarToDatabase();
            m.setCalendar(new Hashtable<>());
            int before = notifications[0];
            check(m.readCalendarFromDatabase(file.toFile()) && m.isImportant(d) && m.getReminderCount() == 1 && notifications[0] == before + 1, "Import/persistence/observer");
            check(m.getFileName().equals(file.toAbsolutePath().toString()), "Import path");
            // Update: Verify chronological export and important status (G).
            Date earlier = new Date(1, 1, 2026);
            m.setReminder(earlier, "Earlier reminder");
            m.exportRemindersToTXT();
            String exported = new String(Files.readAllBytes(Paths.get("Reminders.txt")), java.nio.charset.StandardCharsets.UTF_8);
            check(exported.indexOf("2026-01-01") >= 0 && exported.indexOf("2026-01-01") < exported.indexOf("2026-11-28") && exported.contains("Important: true"), "Sorted export and importance");
            m.deleteReminder(earlier);
            check(new String(Files.readAllBytes(Paths.get("Reminders.txt")), java.nio.charset.StandardCharsets.UTF_8).contains("Software Exam"), "Export");
            before = notifications[0];
            check(m.deleteReminder(d) && m.getReminderCount() == 0 && !m.isImportant(d) && notifications[0] == before + 1, "Delete/count/observer");
            check(m.getValidDays(new Date(1,2,2024)).size() == 29, "Leap month");
        } finally { Files.deleteIfExists(file); Files.deleteIfExists(dir); }
    }
}
