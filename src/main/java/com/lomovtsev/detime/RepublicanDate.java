package com.lomovtsev.detime;

import com.lomovtsev.detime.format.RepublicanDateTimeFormatter;
import com.lomovtsev.detime.names.monthday.RepublicanDay;

import java.io.Serializable;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.util.Objects;

/**
 * A date in the French Republican calendar.
 * <p>
 * The calendar consists of twelve 30-day months followed by five complementary
 * days (six in a leap year), which are collected in month 13,
 * {@link RepublicanMonth#SANS_CULOTTIDES}.
 * <p>
 * Year I starts on 22 September 1792. Leap years follow the arithmetic rule
 * proposed by Delambre and Romme: a year is leap if it is divisible by 4,
 * except century years not divisible by 400, and year 4000 is common.
 * This instance is immutable and thread-safe.
 */
public final class RepublicanDate implements Comparable<RepublicanDate>, Serializable {

    private static final long serialVersionUID = 1L;

    public static final int MIN_YEAR = 1;

    private static final long EPOCH_DAY = LocalDate.of(1792, 9, 22).toEpochDay();
    private static final int MONTHS_PER_YEAR = 13;
    private static final int REGULAR_MONTHS = 12;
    private static final int DAYS_IN_REGULAR_MONTH = 30;

    private final int year;
    private final int dayOfYear;

    private RepublicanDate(int year, int dayOfYear) {
        this.year = year;
        this.dayOfYear = dayOfYear;
    }

    // ------------------------------------------------------------------ factories

    public static RepublicanDate now() {
        return from(LocalDate.now());
    }

    public static RepublicanDate now(Clock clock) {
        return from(LocalDate.now(Objects.requireNonNull(clock, "clock")));
    }

    public static RepublicanDate now(ZoneId zone) {
        return from(LocalDate.now(Objects.requireNonNull(zone, "zone")));
    }

    public static RepublicanDate of(int year, int month, int dayOfMonth) {
        return of(year, RepublicanMonth.of(month), dayOfMonth);
    }

    public static RepublicanDate of(int year, RepublicanMonth month, int dayOfMonth) {
        Objects.requireNonNull(month, "month");
        validateYear(year);
        int maxDay = month.length(isLeapYear(year));
        if (dayOfMonth < 1 || dayOfMonth > maxDay) {
            throw new DateTimeException("Invalid day-of-month " + dayOfMonth
                    + " for " + month + " " + year);
        }
        int dayOfYear = (month.getNumber() - 1) * DAYS_IN_REGULAR_MONTH + dayOfMonth;
        return new RepublicanDate(year, dayOfYear);
    }

    public static RepublicanDate ofYearDay(int year, int dayOfYear) {
        validateYear(year);
        int length = lengthOfYear(year);
        if (dayOfYear < 1 || dayOfYear > length) {
            throw new DateTimeException("Invalid day-of-year " + dayOfYear
                    + " for year " + year + " (1.." + length + ")");
        }
        return new RepublicanDate(year, dayOfYear);
    }

    /**
     * Obtains an instance from a {@link LocalDate#toEpochDay() epoch day}.
     */
    public static RepublicanDate ofEpochDay(long epochDay) {
        if (epochDay < EPOCH_DAY) {
            throw new DateTimeException("Gregorian epoch day " + epochDay
                    + " predates the French Republican era");
        }
        long delta = epochDay - EPOCH_DAY;
        long low = 1;
        long high = delta / 365L + 2L;
        while (low + 1 < high) {
            long mid = (low + high) >>> 1;
            if (daysBeforeYear(mid) <= delta) {
                low = mid;
            } else {
                high = mid;
            }
        }
        if (low > Integer.MAX_VALUE) {
            throw new DateTimeException("Republican year is out of range: " + low);
        }
        int year = (int) low;
        int dayOfYear = (int) (delta - daysBeforeYear(year) + 1);
        return new RepublicanDate(year, dayOfYear);
    }

    /**
     * Converts a proleptic Gregorian date to a Republican date.
     *
     * @throws DateTimeException if the date is before 22 September 1792
     */
    public static RepublicanDate from(LocalDate gregorianDate) {
        Objects.requireNonNull(gregorianDate, "gregorianDate");
        return ofEpochDay(gregorianDate.toEpochDay());
    }

    // ------------------------------------------------------------------ leap years

    public static boolean isLeapYear(int year) {
        validateYear(year);
        return isLeap(year);
    }

    private static boolean isLeap(long year) {
        return year % 4 == 0
                && (year % 100 != 0 || year % 400 == 0)
                && year % 4000 != 0;
    }

    /**
     * Length of the given Republican year: 365 or 366 days.
     */
    public static int lengthOfYear(int year) {
        validateYear(year);
        return isLeap(year) ? 366 : 365;
    }

    public boolean isLeapYear() {
        return isLeap(year);
    }

    public int lengthOfYear() {
        return isLeap(year) ? 366 : 365;
    }

    public int lengthOfMonth() {
        return getMonth().length(isLeap(year));
    }

    private static void validateYear(int year) {
        if (year < MIN_YEAR) {
            throw new DateTimeException("Invalid Republican year: " + year);
        }
    }

    private static long daysBeforeYear(long year) {
        long previousYears = year - 1;
        return previousYears * 365L
                + previousYears / 4L
                - previousYears / 100L
                + previousYears / 400L
                - previousYears / 4000L;
    }

    // ------------------------------------------------------------------ conversion

    public long toEpochDay() {
        return EPOCH_DAY + daysBeforeYear(year) + dayOfYear - 1;
    }

    public LocalDate toLocalDate() {
        return LocalDate.ofEpochDay(toEpochDay());
    }

    // ------------------------------------------------------------------ accessors

    public int getYear() {
        return year;
    }

    public RepublicanMonth getMonth() {
        return RepublicanMonth.of(getMonthValue());
    }

    public int getMonthValue() {
        return dayOfYear <= 360 ? (dayOfYear - 1) / 30 + 1 : 13;
    }

    public int getDayOfMonth() {
        return dayOfYear <= 360 ? (dayOfYear - 1) % 30 + 1 : dayOfYear - 360;
    }

    public int getDayOfYear() {
        return dayOfYear;
    }

    public boolean isComplementaryDay() {
        return dayOfYear > 360;
    }

    /**
     * Returns the day within its décade (1..10).
     *
     * @throws DateTimeException for complementary days, which are not part of a décade
     */
    public DayOfDecade getDayOfDecade() {
        if (isComplementaryDay()) {
            throw new DateTimeException("Complementary days are not part of a décade");
        }
        return DayOfDecade.of((getDayOfMonth() - 1) % 10 + 1);
    }

    /**
     * Returns the rural-calendar name of this day.
     */
    public RepublicanDay getRuralDay() {
        return getMonth().dayOfMonth(getDayOfMonth());
    }

    /**
     * Human-readable French name of this day, for example {@code Raisin}
     * or {@code La Fête de la Vertu}.
     */
    public String getDayName() {
        return getRuralDay().getDisplayName();
    }

    public String getMonthName() {
        return getMonth().getDisplayName();
    }

    // ------------------------------------------------------------------ adjustments

    public RepublicanDate withYear(int newYear) {
        validateYear(newYear);
        int newLength = lengthOfYear(newYear);
        return ofYearDay(newYear, Math.min(dayOfYear, newLength));
    }

    public RepublicanDate withMonth(int month) {
        return withMonth(RepublicanMonth.of(month));
    }

    public RepublicanDate withMonth(RepublicanMonth month) {
        Objects.requireNonNull(month, "month");
        int day = Math.min(getDayOfMonth(), month.length(isLeap(year)));
        return of(year, month, day);
    }

    public RepublicanDate withDayOfMonth(int dayOfMonth) {
        return of(year, getMonth(), dayOfMonth);
    }

    public RepublicanDate withDayOfYear(int dayOfYear) {
        return ofYearDay(year, dayOfYear);
    }

    // ------------------------------------------------------------------ arithmetic

    public RepublicanDate plusDays(long days) {
        long epochDay;
        try {
            epochDay = Math.addExact(toEpochDay(), days);
        } catch (ArithmeticException ex) {
            throw new DateTimeException("Republican date overflow", ex);
        }
        return ofEpochDay(epochDay);
    }

    public RepublicanDate minusDays(long days) {
        return plusDays(negate(days));
    }

    /**
     * Adds the given number of décades (ten-day periods).
     */
    public RepublicanDate plusDecades(long decades) {
        long days;
        try {
            days = Math.multiplyExact(decades, 10L);
        } catch (ArithmeticException ex) {
            throw new DateTimeException("Republican date overflow", ex);
        }
        return plusDays(days);
    }

    public RepublicanDate minusDecades(long decades) {
        return plusDecades(negate(decades));
    }

    public RepublicanDate plusMonths(long months) {
        long monthIndex = (long) (year - 1) * MONTHS_PER_YEAR + (getMonthValue() - 1);
        long newIndex = monthIndex + months;
        if (newIndex < 0) {
            throw new DateTimeException("Republican date out of range");
        }
        long newYearLong = newIndex / MONTHS_PER_YEAR + 1;
        if (newYearLong > Integer.MAX_VALUE) {
            throw new DateTimeException("Republican date out of range");
        }
        int newYear = (int) newYearLong;
        int newMonth = (int) (newIndex % MONTHS_PER_YEAR) + 1;
        RepublicanMonth month = RepublicanMonth.of(newMonth);
        int day = Math.min(getDayOfMonth(), month.length(isLeap(newYear)));
        return of(newYear, month, day);
    }

    public RepublicanDate minusMonths(long months) {
        return plusMonths(negate(months));
    }

    public RepublicanDate plusYears(long years) {
        long newYear = (long) year + years;
        if (newYear < MIN_YEAR || newYear > Integer.MAX_VALUE) {
            throw new DateTimeException("Republican date out of range");
        }
        return withYear((int) newYear);
    }

    public RepublicanDate minusYears(long years) {
        return plusYears(negate(years));
    }

    private static long negate(long value) {
        if (value == Long.MIN_VALUE) {
            throw new DateTimeException("Long overflow");
        }
        return -value;
    }

    /**
     * Calculates the amount of time until another date in terms of the given unit.
     * Supported units are {@link ChronoUnit#DAYS}, {@link ChronoUnit#WEEKS},
     * {@link ChronoUnit#MONTHS} and {@link ChronoUnit#YEARS}.
     */
    public long until(RepublicanDate endExclusive, ChronoUnit unit) {
        Objects.requireNonNull(endExclusive, "endExclusive");
        Objects.requireNonNull(unit, "unit");
        switch (unit) {
            case DAYS:
                return endExclusive.toEpochDay() - toEpochDay();
            case WEEKS:
                return (endExclusive.toEpochDay() - toEpochDay()) / 7L;
            case MONTHS: {
                long packed1 = prolepticMonth() * 32L + getDayOfMonth();
                long packed2 = endExclusive.prolepticMonth() * 32L + endExclusive.getDayOfMonth();
                return (packed2 - packed1) / 32L;
            }
            case YEARS: {
                long years = (long) endExclusive.year - year;
                long packed1 = getMonthValue() * 32L + getDayOfMonth();
                long packed2 = endExclusive.getMonthValue() * 32L + endExclusive.getDayOfMonth();
                if (years > 0 && packed2 < packed1) {
                    years--;
                } else if (years < 0 && packed2 > packed1) {
                    years++;
                }
                return years;
            }
            default:
                throw new UnsupportedTemporalTypeException("Unsupported unit: " + unit);
        }
    }

    private long prolepticMonth() {
        return (long) (year - 1) * MONTHS_PER_YEAR + (getMonthValue() - 1);
    }

    // ------------------------------------------------------------------ comparison

    public boolean isBefore(RepublicanDate other) {
        return compareTo(other) < 0;
    }

    public boolean isAfter(RepublicanDate other) {
        return compareTo(other) > 0;
    }

    public boolean isEqual(RepublicanDate other) {
        return compareTo(other) == 0;
    }

    @Override
    public int compareTo(RepublicanDate other) {
        int cmp = Integer.compare(year, other.year);
        return cmp != 0 ? cmp : Integer.compare(dayOfYear, other.dayOfYear);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof RepublicanDate)) {
            return false;
        }
        RepublicanDate other = (RepublicanDate) obj;
        return year == other.year && dayOfYear == other.dayOfYear;
    }

    @Override
    public int hashCode() {
        return 31 * year + dayOfYear;
    }

    // ------------------------------------------------------------------ date-time and formatting

    public RepublicanDateTime atStartOfDay() {
        return RepublicanDateTime.of(this, DecimalTime.MIDNIGHT);
    }

    public RepublicanDateTime atTime(DecimalTime time) {
        return RepublicanDateTime.of(this, time);
    }

    public RepublicanDateTime atTime(int hour, int minute, int second) {
        return RepublicanDateTime.of(this, DecimalTime.of(hour, minute, second));
    }

    public String format(RepublicanDateTimeFormatter formatter) {
        return Objects.requireNonNull(formatter, "formatter").format(this);
    }

    public static RepublicanDate parse(CharSequence text) {
        return RepublicanDateTimeFormatter.ISO_DATE.parseDate(text);
    }

    public static RepublicanDate parse(CharSequence text, RepublicanDateTimeFormatter formatter) {
        return Objects.requireNonNull(formatter, "formatter").parseDate(text);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder(10);
        appendPadded(result, year, 4);
        result.append('-');
        appendPadded(result, getMonthValue(), 2);
        result.append('-');
        appendPadded(result, getDayOfMonth(), 2);
        return result.toString();
    }

    static void appendPadded(StringBuilder out, long value, int width) {
        String text = Long.toString(value);
        for (int i = text.length(); i < width; i++) {
            out.append('0');
        }
        out.append(text);
    }
}
