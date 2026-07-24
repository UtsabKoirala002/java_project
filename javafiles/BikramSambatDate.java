package com.campus.booking.util;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Converts between Bikram Sambat (BS) calendar dates — as typed into the
 * Booking Form's "Start date (BS)" / "End date (BS)" fields, e.g. "5 Shrawan
 * 2083" — and java.time.LocalDate (AD/Gregorian), which the rest of the
 * system (BookingManager, Booking.startTime/endTime) works in.
 *
 * NOTE ON DATA ACCURACY: the Nepali calendar is lunisolar and month lengths
 * are fixed by the Nepal Calendar Determination Committee year by year, so
 * there is no formula — only a lookup table. BS 2083 Baishakh 1 falling on
 * Tuesday 14 April 2026 (and 2083 being a plain 365-day year with no Adhik
 * Mas) is the one anchor point independently confirmed for this build; the
 * per-month day counts below (and the neighbouring years) are a best-effort
 * approximation for demo purposes and should be swapped for the Government's
 * published table before this is used for real scheduling.
 */
public final class BikramSambatDate {

    public static final String[] MONTH_NAMES = {
            "Baishakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
            "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    };

    private static final int REFERENCE_YEAR = 2083;
    private static final LocalDate REFERENCE_AD_DATE = LocalDate.of(2026, 4, 14); // Baishakh 1, 2083

    /** Days-per-month for each supported BS year. Each row sums to 365 (see class note above). */
    private static final Map<Integer, int[]> MONTH_LENGTHS = new LinkedHashMap<>();
    static {
        MONTH_LENGTHS.put(2079, new int[]{31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30});
        MONTH_LENGTHS.put(2080, new int[]{31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30});
        MONTH_LENGTHS.put(2081, new int[]{31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 31});
        MONTH_LENGTHS.put(2082, new int[]{31, 31, 32, 32, 31, 30, 30, 29, 30, 30, 29, 30});
        MONTH_LENGTHS.put(2083, new int[]{31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30});
        MONTH_LENGTHS.put(2084, new int[]{31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30});
        MONTH_LENGTHS.put(2085, new int[]{31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30});
        MONTH_LENGTHS.put(2086, new int[]{31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30});
        MONTH_LENGTHS.put(2087, new int[]{31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30});
    }

    private final int year;
    private final int month; // 1-12
    private final int day;

    private BikramSambatDate(int year, int month, int day) {
        this.year = year;
        this.month = month;
        this.day = day;
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public int getDay() {
        return day;
    }

    public String getMonthName() {
        return MONTH_NAMES[month - 1];
    }

    @Override
    public String toString() {
        return day + " " + getMonthName() + " " + year;
    }

    /**
     * Parses a "D MonthName YYYY" string, e.g. "5 Shrawan 2083".
     *
     * @throws IllegalArgumentException if the text is malformed, the month name is
     *                                   unrecognised, the year is outside the supported
     *                                   range, or the day is out of range for that month.
     */
    public static BikramSambatDate parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        String[] parts = text.trim().split("\\s+");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Enter the date as \"D MonthName YYYY\", e.g. 5 Shrawan 2083.");
        }
        int day;
        int year;
        try {
            day = Integer.parseInt(parts[0]);
            year = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Day and year must be numbers, e.g. 5 Shrawan 2083.");
        }
        int month = monthIndex(parts[1]);
        if (month < 0) {
            throw new IllegalArgumentException("Unrecognised month \"" + parts[1] + "\".");
        }
        int[] lengths = MONTH_LENGTHS.get(year);
        if (lengths == null) {
            throw new IllegalArgumentException("Year " + year + " BS is outside the supported range ("
                    + MONTH_LENGTHS.keySet().iterator().next() + "-2087).");
        }
        if (day < 1 || day > lengths[month]) {
            throw new IllegalArgumentException(
                    "Day must be between 1 and " + lengths[month] + " for " + MONTH_NAMES[month] + " " + year + ".");
        }
        return new BikramSambatDate(year, month + 1, day);
    }

    private static int monthIndex(String name) {
        for (int i = 0; i < MONTH_NAMES.length; i++) {
            if (MONTH_NAMES[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    /** Converts this BS date to the equivalent Gregorian (AD) LocalDate. */
    public LocalDate toGregorian() {
        long offset = 0;
        if (year == REFERENCE_YEAR) {
            offset = daysFromYearStart(year, month, day);
        } else if (year < REFERENCE_YEAR) {
            offset = daysFromYearStart(year, month, day) - fullYearsSpan(year, REFERENCE_YEAR);
        } else {
            offset = fullYearsSpan(REFERENCE_YEAR, year) + daysFromYearStart(year, month, day);
        }
        return REFERENCE_AD_DATE.plusDays(offset);
    }

    /** Days from Baishakh 1 of `year` up to (and including counting) the given month/day, 0-based. */
    private static long daysFromYearStart(int year, int month, int day) {
        int[] lengths = requireLengths(year);
        long total = day - 1;
        for (int m = 0; m < month - 1; m++) {
            total += lengths[m];
        }
        return total;
    }

    /** Total day-count spanning from Baishakh 1 of fromYear (inclusive) to Baishakh 1 of toYear (exclusive). */
    private static long fullYearsSpan(int fromYear, int toYear) {
        long total = 0;
        for (int y = fromYear; y < toYear; y++) {
            int[] lengths = requireLengths(y);
            for (int len : lengths) {
                total += len;
            }
        }
        return total;
    }

    private static int[] requireLengths(int year) {
        int[] lengths = MONTH_LENGTHS.get(year);
        if (lengths == null) {
            throw new IllegalArgumentException("Year " + year + " BS is outside the supported range.");
        }
        return lengths;
    }
}
