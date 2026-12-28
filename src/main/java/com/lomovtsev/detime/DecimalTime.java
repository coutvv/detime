package com.lomovtsev.detime;

import com.lomovtsev.detime.format.RepublicanDateTimeFormatter;
import com.lomovtsev.detime.temporal.DecimalChronoUnit;

import java.io.Serializable;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Objects;

/**
 * A time of day in French Revolutionary decimal time.
 * <p>
 * The day from midnight to midnight is divided into 10 decimal hours, each
 * hour into 100 decimal minutes and each minute into 100 decimal seconds.
 * Midnight is {@code 00:00:00}, noon is {@code 05:00:00}, and the last
 * representable whole decimal second is {@code 09:99:99}.
 * <p>
 * Internally the time is stored as SI nanoseconds since midnight, so conversion
 * to and from {@link LocalTime} is lossless; accessors expose decimal units.
 * This class is immutable and thread-safe.
 */
public final class DecimalTime implements Comparable<DecimalTime>, Serializable {

    private static final long serialVersionUID = 1L;

    static final long NANOS_PER_DECIMAL_SECOND = 864_000_000L;
    static final long NANOS_PER_DECIMAL_MINUTE = 100L * NANOS_PER_DECIMAL_SECOND;
    static final long NANOS_PER_DECIMAL_HOUR = 100L * NANOS_PER_DECIMAL_MINUTE;
    static final long NANOS_PER_DAY = 10L * NANOS_PER_DECIMAL_HOUR;

    static final int DECIMAL_SECONDS_PER_DAY = 100_000;
    static final int DECIMAL_SECONDS_PER_MINUTE = 100;
    static final int DECIMAL_SECONDS_PER_HOUR = 10_000;

    public static final DecimalTime MIDNIGHT = ofNanoOfDay(0);
    public static final DecimalTime NOON = of(5, 0, 0);

    private final long nanoOfDay;

    private DecimalTime(long nanoOfDay) {
        this.nanoOfDay = nanoOfDay;
    }

    // ------------------------------------------------------------------ factories

    public static DecimalTime now() {
        return from(LocalTime.now());
    }

    public static DecimalTime now(Clock clock) {
        return from(LocalTime.now(Objects.requireNonNull(clock, "clock")));
    }

    public static DecimalTime now(ZoneId zone) {
        return from(LocalTime.now(Objects.requireNonNull(zone, "zone")));
    }

    public static DecimalTime of(int hour, int minute, int second) {
        return of(hour, minute, second, 0);
    }

    /**
     * Obtains an instance from decimal hour, minute, second and an additional
     * SI-nanosecond fraction of a decimal second.
     *
     * @param hour 0..9
     * @param minute 0..99
     * @param second 0..99
     * @param nanoOfSecond SI nanoseconds within the decimal second, 0..863999999
     */
    public static DecimalTime of(int hour, int minute, int second, int nanoOfSecond) {
        validateHour(hour);
        validateMinute(minute);
        validateSecond(second);
        if (nanoOfSecond < 0 || nanoOfSecond >= NANOS_PER_DECIMAL_SECOND) {
            throw new DateTimeException("Invalid nano-of-decimal-second: " + nanoOfSecond);
        }
        long decimalSeconds = (long) hour * DECIMAL_SECONDS_PER_HOUR
                + (long) minute * DECIMAL_SECONDS_PER_MINUTE
                + second;
        return ofNanoOfDay(decimalSeconds * NANOS_PER_DECIMAL_SECOND + nanoOfSecond);
    }

    /**
     * Obtains an instance from a whole decimal second of day, 0..99999.
     */
    public static DecimalTime ofSecondOfDay(int decimalSecondOfDay) {
        if (decimalSecondOfDay < 0 || decimalSecondOfDay >= DECIMAL_SECONDS_PER_DAY) {
            throw new DateTimeException("Invalid decimal second-of-day: " + decimalSecondOfDay);
        }
        return ofNanoOfDay(decimalSecondOfDay * NANOS_PER_DECIMAL_SECOND);
    }

    /**
     * Obtains an instance from SI nanoseconds since midnight.
     */
    public static DecimalTime ofNanoOfDay(long nanoOfDay) {
        if (nanoOfDay < 0 || nanoOfDay >= NANOS_PER_DAY) {
            throw new DateTimeException("Invalid nano-of-day: " + nanoOfDay);
        }
        return new DecimalTime(nanoOfDay);
    }

    public static DecimalTime from(LocalTime localTime) {
        Objects.requireNonNull(localTime, "localTime");
        return ofNanoOfDay(localTime.toNanoOfDay());
    }

    // ------------------------------------------------------------------ conversion

    public LocalTime toLocalTime() {
        return LocalTime.ofNanoOfDay(nanoOfDay);
    }

    // ------------------------------------------------------------------ accessors

    public int getHour() {
        return (int) (nanoOfDay / NANOS_PER_DECIMAL_HOUR);
    }

    public int getMinute() {
        return (int) ((nanoOfDay / NANOS_PER_DECIMAL_MINUTE) % 100L);
    }

    public int getSecond() {
        return (int) ((nanoOfDay / NANOS_PER_DECIMAL_SECOND) % 100L);
    }

    /**
     * Whole decimal seconds since midnight, 0..99999.
     */
    public int getSecondOfDay() {
        return (int) (nanoOfDay / NANOS_PER_DECIMAL_SECOND);
    }

    /**
     * SI nanoseconds within the current decimal second, 0..863999999.
     */
    public int getNanoOfSecond() {
        return (int) (nanoOfDay % NANOS_PER_DECIMAL_SECOND);
    }

    /**
     * SI nanoseconds since midnight.
     */
    public long getNanoOfDay() {
        return nanoOfDay;
    }

    // ------------------------------------------------------------------ adjustments

    private static void validateHour(int hour) {
        if (hour < 0 || hour > 9) {
            throw new DateTimeException("Invalid decimal hour: " + hour);
        }
    }

    private static void validateMinute(int minute) {
        if (minute < 0 || minute > 99) {
            throw new DateTimeException("Invalid decimal minute: " + minute);
        }
    }

    private static void validateSecond(int second) {
        if (second < 0 || second > 99) {
            throw new DateTimeException("Invalid decimal second: " + second);
        }
    }

    public DecimalTime withHour(int hour) {
        validateHour(hour);
        long rest = nanoOfDay % NANOS_PER_DECIMAL_HOUR;
        return ofNanoOfDay((long) hour * NANOS_PER_DECIMAL_HOUR + rest);
    }

    public DecimalTime withMinute(int minute) {
        validateMinute(minute);
        long hourPart = (nanoOfDay / NANOS_PER_DECIMAL_HOUR) * NANOS_PER_DECIMAL_HOUR;
        long rest = nanoOfDay % NANOS_PER_DECIMAL_MINUTE;
        return ofNanoOfDay(hourPart + (long) minute * NANOS_PER_DECIMAL_MINUTE + rest);
    }

    public DecimalTime withSecond(int second) {
        validateSecond(second);
        long minutePart = (nanoOfDay / NANOS_PER_DECIMAL_MINUTE) * NANOS_PER_DECIMAL_MINUTE;
        long rest = nanoOfDay % NANOS_PER_DECIMAL_SECOND;
        return ofNanoOfDay(minutePart + (long) second * NANOS_PER_DECIMAL_SECOND + rest);
    }

    public DecimalTime withSecondOfDay(int decimalSecondOfDay) {
        if (decimalSecondOfDay < 0 || decimalSecondOfDay >= DECIMAL_SECONDS_PER_DAY) {
            throw new DateTimeException("Invalid decimal second-of-day: " + decimalSecondOfDay);
        }
        long fraction = nanoOfDay % NANOS_PER_DECIMAL_SECOND;
        return ofNanoOfDay(decimalSecondOfDay * NANOS_PER_DECIMAL_SECOND + fraction);
    }

    public DecimalTime withNanoOfSecond(int nanoOfSecond) {
        if (nanoOfSecond < 0 || nanoOfSecond >= NANOS_PER_DECIMAL_SECOND) {
            throw new DateTimeException("Invalid nano-of-decimal-second: " + nanoOfSecond);
        }
        long secondPart = (nanoOfDay / NANOS_PER_DECIMAL_SECOND) * NANOS_PER_DECIMAL_SECOND;
        return ofNanoOfDay(secondPart + nanoOfSecond);
    }

    // ------------------------------------------------------------------ arithmetic

    public DecimalTime plusNanos(long nanos) {
        long add = Math.floorMod(nanos, NANOS_PER_DAY);
        return ofNanoOfDay((nanoOfDay + add) % NANOS_PER_DAY);
    }

    public DecimalTime minusNanos(long nanos) {
        return plusNanos(negate(nanos));
    }

    public DecimalTime plusDecimalSeconds(long seconds) {
        long add = Math.floorMod(seconds, DECIMAL_SECONDS_PER_DAY) * NANOS_PER_DECIMAL_SECOND;
        return plusNanos(add);
    }

    public DecimalTime minusDecimalSeconds(long seconds) {
        return plusDecimalSeconds(negate(seconds));
    }

    public DecimalTime plusDecimalMinutes(long minutes) {
        long perDay = NANOS_PER_DAY / NANOS_PER_DECIMAL_MINUTE;
        long add = Math.floorMod(minutes, perDay) * NANOS_PER_DECIMAL_MINUTE;
        return plusNanos(add);
    }

    public DecimalTime minusDecimalMinutes(long minutes) {
        return plusDecimalMinutes(negate(minutes));
    }

    public DecimalTime plusDecimalHours(long hours) {
        long perDay = NANOS_PER_DAY / NANOS_PER_DECIMAL_HOUR;
        long add = Math.floorMod(hours, perDay) * NANOS_PER_DECIMAL_HOUR;
        return plusNanos(add);
    }

    public DecimalTime minusDecimalHours(long hours) {
        return plusDecimalHours(negate(hours));
    }

    /**
     * Adds an amount expressed in the given decimal unit, wrapping within a day.
     * Units of a day or longer leave the time of day unchanged.
     */
    public DecimalTime plus(long amountToAdd, DecimalChronoUnit unit) {
        Objects.requireNonNull(unit, "unit");
        switch (unit) {
            case SECOND:
                return plusDecimalSeconds(amountToAdd);
            case MINUTE:
                return plusDecimalMinutes(amountToAdd);
            case HOUR:
                return plusDecimalHours(amountToAdd);
            default:
                return this;
        }
    }

    public DecimalTime minus(long amountToSubtract, DecimalChronoUnit unit) {
        return plus(negate(amountToSubtract), unit);
    }

    /**
     * Calculates the amount of decimal time until another time.
     * The result is truncated toward zero, like {@link LocalTime#until}.
     */
    public long until(DecimalTime endExclusive, DecimalChronoUnit unit) {
        Objects.requireNonNull(endExclusive, "endExclusive");
        Objects.requireNonNull(unit, "unit");
        long difference = endExclusive.nanoOfDay - nanoOfDay;
        switch (unit) {
            case SECOND:
                return difference / NANOS_PER_DECIMAL_SECOND;
            case MINUTE:
                return difference / NANOS_PER_DECIMAL_MINUTE;
            case HOUR:
                return difference / NANOS_PER_DECIMAL_HOUR;
            default:
                return 0;
        }
    }

    private static long negate(long value) {
        if (value == Long.MIN_VALUE) {
            throw new DateTimeException("Long overflow");
        }
        return -value;
    }

    // ------------------------------------------------------------------ comparison

    public boolean isBefore(DecimalTime other) {
        return nanoOfDay < other.nanoOfDay;
    }

    public boolean isAfter(DecimalTime other) {
        return nanoOfDay > other.nanoOfDay;
    }

    public boolean isEqual(DecimalTime other) {
        return nanoOfDay == other.nanoOfDay;
    }

    @Override
    public int compareTo(DecimalTime other) {
        return Long.compare(nanoOfDay, other.nanoOfDay);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof DecimalTime)) {
            return false;
        }
        return nanoOfDay == ((DecimalTime) obj).nanoOfDay;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(nanoOfDay);
    }

    // ------------------------------------------------------------------ formatting

    public String format(RepublicanDateTimeFormatter formatter) {
        return Objects.requireNonNull(formatter, "formatter").format(this);
    }

    public static DecimalTime parse(CharSequence text) {
        return RepublicanDateTimeFormatter.ISO_TIME.parseTime(text);
    }

    public static DecimalTime parse(CharSequence text, RepublicanDateTimeFormatter formatter) {
        return Objects.requireNonNull(formatter, "formatter").parseTime(text);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder(12);
        RepublicanDate.appendPadded(result, getHour(), 2);
        result.append(':');
        RepublicanDate.appendPadded(result, getMinute(), 2);
        result.append(':');
        RepublicanDate.appendPadded(result, getSecond(), 2);
        long decimalNanos = (long) getNanoOfSecond() * 1000L / 864L;
        if (decimalNanos != 0) {
            StringBuilder fraction = new StringBuilder(9);
            RepublicanDate.appendPadded(fraction, decimalNanos, 9);
            int end = fraction.length();
            while (end > 0 && fraction.charAt(end - 1) == '0') {
                end--;
            }
            if (end > 0) {
                result.append('.');
                result.append(fraction, 0, end);
            }
        }
        return result.toString();
    }
}
