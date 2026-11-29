package date;

public class DateTest
{
    public static void main(String[] args)
    {
        Date date1 = new Date(4, 11, 2026);
        Date date2 = new Date(4, 11, 2026);
        Date date3 = new Date(5, 11, 2026);

        // Test equals()
        System.out.println("date1 equals date2: "
                + date1.equals(date2));

        System.out.println("date1 equals date3: "
                + date1.equals(date3));

        // Test hashCode()
        System.out.println("Same hashCode: "
                + (date1.hashCode() == date2.hashCode()));

        // Update: Verify equality and hashCode consistency.
        System.out.println("\n--- Equality Tests ---");

        check("Equal dates", date1.equals(date2));

        check("Different dates", !date1.equals(date3));

        check("Equal dates have equal hashCodes",
                date1.hashCode() == date2.hashCode());

        check("Reflexivity", date1.equals(date1));

        check("Symmetry",
                date1.equals(date2) && date2.equals(date1));

        Date date4 = new Date(4, 11, 2026);

        check("Transitivity",
                date1.equals(date2) &&
                date2.equals(date4) &&
                date1.equals(date4));

        check("Null comparison", !date1.equals(null));

        check("Different object type",
                !date1.equals("2026-11-04"));

        // Update: Verify the Representation Invariant.
        System.out.println("\n--- Invalid Date Tests ---");

        testInvalidDate("Zero year", 1, 1, 0);

        testInvalidDate("Negative year", 1, 1, -2026);

        testInvalidDate("Zero month", 1, 0, 2026);

        testInvalidDate("Invalid month", 1, 13, 2026);

        testInvalidDate("Zero day", 0, 1, 2026);

        testInvalidDate("Invalid day", 32, 1, 2026);

        testInvalidDate("April 31", 31, 4, 2026);

        testInvalidDate("February 29 in non-leap year",
                29, 2, 2025);

        // Update: Verify valid dates and leap years.
        System.out.println("\n--- Valid Date Tests ---");

        testValidDate("Regular date", 4, 11, 2026);

        testValidDate("Leap year", 29, 2, 2024);

        testValidDate("Last day of January", 31, 1, 2026);

        testValidDate("Last day of April", 30, 4, 2026);

        // Update: Verify chronological comparison.
        System.out.println("\n--- Date Comparison Tests ---");

        check("Equal dates comparison",
                date1.compareTo(date2) == 0);

        check("Earlier date comparison",
                date1.compareTo(date3) < 0);

        check("Later date comparison",
                date3.compareTo(date1) > 0);
    }

    // Update: Display the result of each test.
    private static void check(String testName, boolean passed)
    {
        System.out.println(testName + ": "
                + (passed ? "PASS" : "FAIL"));
        // Update: Fail the test automatically when a check fails (G).
        if (!passed) throw new AssertionError(testName);
    }

    // Update: Verify that invalid dates are rejected.
    private static void testInvalidDate(
            String testName, int day, int month, int year)
    {
        try
        {
            new Date(day, month, year);

            check(testName, false);
        }
        catch (IllegalArgumentException |
               java.time.DateTimeException e)
        {
            check(testName, true);
        }
    }

    // Update: Verify that valid dates are accepted.
    private static void testValidDate(
            String testName, int day, int month, int year)
    {
        try
        {
            Date validDate = new Date(day, month, year);

            check(testName,
                    validDate.getDay() == day &&
                    validDate.getMonth() == month &&
                    validDate.getYear() == year);
        }
        catch (IllegalArgumentException |
               java.time.DateTimeException e)
        {
            check(testName, false);
        }
    }
}