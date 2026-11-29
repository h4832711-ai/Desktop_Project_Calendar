
package reminderModel;

import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.Observable;

// Update: Used to sort reminders before exporting.
import java.util.Collections;

// Update: JFileChooser is now handled by the View.

import date.Date;
import reminderAPI.IReminderModel;

import java.io.PrintWriter;

// Observer Pattern - Student 2
// The Model acts as the Observable subject.
public class ReminderModel extends Observable
        implements IReminderModel, Serializable
{
    // Static variables
    private static final long serialVersionUID = 1L;

    // Singleton Pattern - Student 1
    private static final ReminderModel instance =
            new ReminderModel();

    public static ReminderModel getInstance()
    {
        return instance;
    }

    // Instance variables
    private Hashtable<Date, String> calendar;
    private String fileName;
    private Hashtable<Date, Boolean> importantReminders;

    // Private constructor for Singleton
    private ReminderModel()
    {
        super();
        calendar = new Hashtable<Date, String>();
        importantReminders = new Hashtable<Date, Boolean>();
        fileName = "calendar.ser";
    }

    // Basic Getters
    @Override
    public String getReminder(Date date)
    {
        return calendar.get(date);
    }

    @Override
    public int getReminderCount()
    {
        return calendar.size();
    }

    // FR-03: Search Reminders - Student 2
    // Searches all reminder texts using a keyword.
    // The search is case-insensitive and returns matching reminders.
    @Override
    public Hashtable<Date, String> searchReminders(String keyword)
    {
        Hashtable<Date, String> results = new Hashtable<>();

        if (keyword == null || keyword.trim().isEmpty())
        {
            return results;
        }

        String searchText =
            keyword.trim().toLowerCase(java.util.Locale.ROOT);

        for (Date date : calendar.keySet())
        {
            String reminder = calendar.get(date);

            if (reminder != null &&
                reminder.toLowerCase(java.util.Locale.ROOT)
                        .contains(searchText))
            {
                results.put(date, reminder);
            }
        }

        return results;
    }

    // FR-04: View All Reminders - Student 2
    // Returns a copy of all saved reminders.
    // Protects the original calendar from external modifications.
    @Override
    public Hashtable<Date, String> getAllReminders()
    {
        return new Hashtable<Date, String>(calendar);
    }

    // Update: Return a defensive copy to prevent representation exposure.
    @Override
    public Hashtable<Date, String> getCalendar()
    {
        return new Hashtable<Date, String>(calendar);
    }

    @Override
    public String getFileName()
    {
        return fileName;
    }

    @Override
    public Date getCurrentDate()
    {
        return new Date();
    }

    // Basic Setters

    // Observer Pattern - Student 2
    // Notify registered observers whenever a reminder is
    // added or updated, so the View can refresh automatically.
    @Override
    public void setReminder(Date date, String text)
    {
        // Update: Validate Model inputs.
        if (date == null || text == null || text.trim().isEmpty())
        {
            throw new IllegalArgumentException(
                "Reminder date and text must not be empty."
            );
        }

        calendar.put(date, text);

        setChanged();
        notifyObservers();
    }

    // Update: Copy incoming data to protect the internal representation.
    @Override
    public void setCalendar(
            Hashtable<Date, String> databaseCalendar)
    {
        if (databaseCalendar == null)
        {
            throw new IllegalArgumentException(
                "Calendar cannot be null."
            );
        }

        this.calendar =
            new Hashtable<Date, String>(databaseCalendar);

        // Update: Remove important statuses for nonexistent reminders.
        importantReminders.keySet().retainAll(calendar.keySet());

        // Update: Notify observers after replacing calendar data.
        // Observer Pattern - Student 2
        setChanged();
        notifyObservers();
    }

    @Override
    public void setFileName(String fileName)
    {
        if (fileName != null && !fileName.isEmpty())
        {
            this.fileName = fileName;
        }
    }

    // Delete Reminder - Student 1
    @Override
    public boolean deleteReminder(Date date)
    {
        if (date == null || !calendar.containsKey(date))
        {
            return false;
        }

        calendar.remove(date);
        importantReminders.remove(date);

        // Observer Pattern: Notify the View after deleting a reminder.
        setChanged();
        notifyObservers();
        return true;
    }

    @Override
    public void setImportant(Date date, boolean important)
    {
        if (date != null && calendar.containsKey(date))
        {
            importantReminders.put(date, important);
           // Observer Pattern: Notify the View when importance changes.
            setChanged();
            notifyObservers();
        }
    }

    @Override
    public boolean isImportant(Date date)
    {
        return importantReminders.getOrDefault(date, false);
    }

    // Get list of years
    @Override
    public ArrayList<Integer> getYears()
    {
        int startingYear = 2000;
        int maxYear = 2050;

        ArrayList<Integer> years =
                new ArrayList<Integer>();

        for (int year = startingYear; year <= maxYear; year++)
        {
            years.add(year);
        }

        return years;
    }

    // Get list of months
    @Override
    public ArrayList<String> getMonths()
    {
        String[] monthsArray = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
        };

        return new ArrayList<String>(
            Arrays.asList(monthsArray)
        );
    }

    // Get list of valid days
    @Override
    public ArrayList<Integer> getValidDays(Date date)
    {
        int maxDay = Date.maxDayOfMonthAndYear(
            date.getYear(),
            date.getMonth()
        );

        ArrayList<Integer> validDays =
                new ArrayList<Integer>();

        for (int day = 1; day <= maxDay; day++)
        {
            validDays.add(day);
        }

        return validDays;
    }

    // Save reminders to database file
    @Override
    public void WriteCalendarToDatabase() throws IOException
    {
        try (ObjectOutputStream outputfile =
                new ObjectOutputStream(
                    Files.newOutputStream(Paths.get(fileName))
                ))
        {
            // Save reminders
            outputfile.writeObject(calendar);

            // Save Important status
            outputfile.writeObject(importantReminders);
        }
    }

    // Update: Export reminders in chronological order.
    @Override
    public void exportRemindersToTXT() throws IOException
    {
        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(Paths.get("Reminders.txt"))))
        {
            // Update: Sort reminder dates before exporting.
            ArrayList<Date> sortedDates =
                new ArrayList<>(calendar.keySet());

            Collections.sort(sortedDates);

            for (Date date : sortedDates)
            {
                writer.println("Date: " + date);
                writer.println("Reminder: " + calendar.get(date));
                writer.println("Important: " + isImportant(date));
                writer.println("--------------------------------");
            }

            // Update: Detect errors occurring during text export.
            if (writer.checkError())
            {
                throw new IOException("Failed to write reminders.");
            }
        }
    }

    // Import reminders from database file
    // Update: Receive the selected file from the Controller
    // instead of opening a GUI dialog inside the Model.
    @Override
    public boolean readCalendarFromDatabase(File inputFile)
            throws IOException, ClassNotFoundException
    {
        // Update: Validate the selected file.
        if (inputFile == null)
        {
            return false;
        }

        // Update: Load data into temporary variables before
        // replacing the current calendar.
        Hashtable<Date, String> loadedCalendar =
            new Hashtable<Date, String>();

        Hashtable<Date, Boolean> loadedImportant =
            new Hashtable<Date, Boolean>();

        try (ObjectInputStream inputStream =
                new ObjectInputStream(
                    Files.newInputStream(inputFile.toPath())
                ))
        {
            Object data = inputStream.readObject();

            if (!(data instanceof Hashtable))
            {
                throw new ClassNotFoundException(
                    "Unable to interpret file"
                );
            }

            // Update: Validate reminder keys and values before importing.
            Hashtable<?, ?> reminderData = (Hashtable<?, ?>) data;

            for (Object key : reminderData.keySet())
            {
                Object value = reminderData.get(key);

                if (!(key instanceof Date) ||
                    !(value instanceof String))
                {
                    throw new IOException("Invalid reminder data.");
                }

                // Update: Recheck the Date RI after deserialization.
                Date importedDate = (Date) key;
                try
                {
                    new Date(importedDate.getDay(), importedDate.getMonth(),
                             importedDate.getYear());
                }
                catch (IllegalArgumentException | java.time.DateTimeException e)
                {
                    throw new IOException("Invalid imported date.", e);
                }

                loadedCalendar.put(importedDate, (String) value);
            }

            // Read Important status
            try
            {
                Object importantData = inputStream.readObject();

                if (importantData instanceof Hashtable)
                {
                    // Update: Validate imported important statuses.
                    Hashtable<?, ?> statusData =
                        (Hashtable<?, ?>) importantData;

                    for (Object key : statusData.keySet())
                    {
                        Object value = statusData.get(key);

                        if (!(key instanceof Date) ||
                            !(value instanceof Boolean))
                        {
                            throw new IOException(
                                "Invalid important status data."
                            );
                        }

                        loadedImportant.put(
                            (Date) key,
                            (Boolean) value
                        );
                    }
                }
                else
                {
                    // Update: Reject invalid important data instead of silently losing it.
                    throw new IOException("Invalid important status data.");
                }
            }
            catch (java.io.EOFException e)
            {
                // Support old files that contain reminders only
                loadedImportant =
                    new Hashtable<Date, Boolean>();
            }
        }

        // Update: Replace the current data after successful reading.
        this.calendar =
            new Hashtable<Date, String>(loadedCalendar);

        this.importantReminders =
            new Hashtable<Date, Boolean>(loadedImportant);

        // Update: Remove important statuses for nonexistent reminders.
        importantReminders.keySet().retainAll(calendar.keySet());

        // Update: Preserve the full path of the imported file.
        this.fileName = inputFile.getAbsolutePath();

        // Observer Pattern: Notify the View after importing reminders.
        setChanged();
        notifyObservers(fileName);

        return true;
    }
}
