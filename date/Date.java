
package date;

import java.io.Serializable;
import java.time.LocalDate;

public final class Date implements Serializable, Comparable<Date>
{
    /**
     * Utility Class that represents a date by day, month & year.
     * The date instances of this class represent a key identification
     * for hash data structures, there it overwrites hashCode & equals.
     * This class implements Serializable so that is could be written in binary format to streams.
     */

    // Static variables:
    private static final long serialVersionUID = -3524210606929611060L;

    // Instance Variables
    private final int day;
    private final int month;
    private final int year;

    /*
     * Abstraction Function (AF):
     * AF(c) = the calendar date represented by c.day, c.month, and c.year.
     *
     * Representation Invariant (RI):
     * 1. year > 0
     * 2. 1 <= month <= 12
     * 3. 1 <= day <= maxDayOfMonthAndYear(year, month)
     *
     * The constructor enforces the RI by using LocalDate.
     */

    // Update: The customized constructor also explicitly validates
    // that the year is strictly positive to fully enforce the RI.

    // Customized Constructor:
    // Update: Added positive year validation before LocalDate validation.
    public Date(int day, int month, int year)
    {
        // RI Fix: Ensure that the year is strictly positive.
        if (year <= 0)
        {
            throw new IllegalArgumentException(
                "Year must be greater than zero."
            );
        }

        LocalDate validatedDate = LocalDate.of(year, month, day);

        this.day = validatedDate.getDayOfMonth();
        this.month = validatedDate.getMonthValue();
        this.year = validatedDate.getYear();
    }

    // No argument Constructor:
    public Date()
    {
        LocalDate date = LocalDate.now();
        this.day = date.getDayOfMonth();
        this.month = date.getMonthValue();
        this.year = date.getYear();
    }

    // Getters:
    public int getDay() {return day;}
    public int getMonth() {return month;}
    public int getYear() {return year;}

    // Generates a hash code based on the date values.
    @Override
    public int hashCode()
    {
        return java.util.Objects.hash(day, month, year);
    }

    // Check equation of two dates
    @Override
    public boolean equals(Object obj)
    {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;

        Date other = (Date) obj;

        if (day != other.day)
            return false;
        if (month != other.month)
            return false;
        if (year != other.year)
            return false;

        return true;
    }

    // Compare two dates:
    @Override
    public int compareTo(Date parameterDate)
    {
        LocalDate thisDate, otherDate;

        thisDate = LocalDate.of(this.year, this.month, this.day);
        otherDate = LocalDate.of(
            parameterDate.year,
            parameterDate.month,
            parameterDate.day
        );

        return thisDate.compareTo(otherDate);
    }

    // Return string format represting date:
    @Override
    public String toString()
    {
        return (LocalDate.of(
            getYear(),
            getMonth(),
            getDay()
        )).toString();
    }

    // Return max valid day according to year and month
    public static int maxDayOfMonthAndYear(int year, int month)
    {
        switch (month)
        {
            case 1: case 3: case 5: case 7:
            case 8: case 10: case 12:
                return 31;

            case 4: case 6: case 9: case 11:
                return 30;

            case 2:
                if (LocalDate.of(year, 1, 1).isLeapYear())
                    return 29;
                else return 28;

            default: return 0; //invalid month
        }
    }
}
