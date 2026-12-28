package com.lomovtsev.detime;

import com.lomovtsev.detime.format.RepublicanDateTimeFormatter;
import com.lomovtsev.detime.names.monthday.RepublicanDay;
import com.lomovtsev.detime.temporal.DecimalChronoUnit;

import java.io.Serializable;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Objects;

/**
 * A date-time in the French Republican calendar and decimal time.
 * <p>
 * This class combines {@link RepublicanDate} and {@link DecimalTime}.
 * Time arithmetic carries across day boundaries, just like
 * {@link LocalDateTime}. This class is immutable and thread-safe.
 */
public final class RepublicanDateTime implements Comparable<RepublicanDateTime>, Serializable {

    private static final long serialVersionUID = 1L;

    private final RepublicanDate date;
    private final DecimalTime time;

    private RepublicanDateTime(RepublicanDate date, DecimalTime time) {
        this.date = date;
        this.time = time;
    }

    // ------------------------------------------------------------------ factories

    public static RepublicanDateTime now() {
        return from(LocalDateTime.now());
    }

    public static RepublicanDateTime now(Clock clock) {
        return from(LocalDateTime.now(Objects.requireNonNull(clock, "clock")));
    }

    public static RepublicanDateTime now(ZoneId zone) {
        return from(LocalDateTime.now(Objects.requireNonNull(zone, "zone")));
    }

    public static RepublicanDateTime of(RepublicanDate date, DecimalTime time) {
        return new RepublicanDateTime(
                Objects.requireNonNull(date, "date"),
                Objects.requireNonNull(time, "time")
        );
    }

    public static RepublicanDateTime of(RepublicanDate date, int hour, int minute, int second) {
        return of(date, DecimalTime.of(hour, minute, second));
    }

    public static RepublicanDateTime of(int year, int month, int dayOfMonth,
                                        int hour, int minute, int second) {
        return of(RepublicanDate.of(year, month, dayOfMonth), DecimalTime.of(hour, minute, second));
    }

    public static RepublicanDateTime of(int year, RepublicanMonth month, int dayOfMonth,
                                        int hour, int minute, int second) {
        return of(RepublicanDate.of(year, month, dayOfMonth), DecimalTime.of(hour, minute, second));
    }

    public static RepublicanDateTime from(LocalDateTime gregorianDateTime) {
        Objects.requireNonNull(gregorianDateTime, "gregorianDateTime");
        return new RepublicanDateTime(
                RepublicanDate.from(gregorianDateTime.toLocalDate()),
                DecimalTime.from(gregorianDateTime.toLocalTime())
        );
    }

    public static RepublicanDateTime from(LocalDate date, LocalTime time) {
        return new RepublicanDateTime(
                RepublicanDate.from(date),
                DecimalTime.from(time)
        );
    }

    // ------------------------------------------------------------------ conversion

    public LocalDateTime toLocalDateTime() {
        return LocalDateTime.of(date.toLocalDate(), time.toLocalTime());
    }

    // ------------------------------------------------------------------ accessors

    public RepublicanDate getDate() {
        return date;
    }

    public DecimalTime getTime() {
        return time;
    }

    public int getYear() {
        return date.getYear();
    }

    public RepublicanMonth getMonth() {
        return date.getMonth();
    }

    public int getMonthValue() {
        return date.getMonthValue();
    }

    public int getDayOfMonth() {
        return date.getDayOfMonth();
    }

    public int getDayOfYear() {
        return date.getDayOfYear();
    }

    public boolean isLeapYear() {
        return date.isLeapYear();
    }

    public boolean isComplementaryDay() {
        return date.isComplementaryDay();
    }

    public DayOfDecade getDayOfDecade() {
        return date.getDayOfDecade();
    }

    public RepublicanDay getRuralDay() {
        return date.getRuralDay();
    }

    public String getDayName() {
        return date.getDayName();
    }

    public int getHour() {
        return time.getHour();
    }

    public int getMinute() {
        return time.getMinute();
    }

    public int getSecond() {
        return time.getSecond();
    }

    // ------------------------------------------------------------------ adjustments

    public RepublicanDateTime withDate(RepublicanDate newDate) {
        return of(newDate, time);
    }

    public RepublicanDateTime withTime(DecimalTime newTime) {
        return of(date, newTime);
    }

    public RepublicanDateTime withYear(int year) {
        return withDate(date.withYear(year));
    }

    public RepublicanDateTime withMonth(int month) {
        return withDate(date.withMonth(month));
    }

    public RepublicanDateTime withMonth(RepublicanMonth month) {
        return withDate(date.withMonth(month));
    }

    public RepublicanDateTime withDayOfMonth(int dayOfMonth) {
        return withDate(date.withDayOfMonth(dayOfMonth));
    }

    public RepublicanDateTime withDayOfYear(int dayOfYear) {
        return withDate(date.withDayOfYear(dayOfYear));
    }

    public RepublicanDateTime withHour(int hour) {
        return withTime(time.withHour(hour));
    }

    public RepublicanDateTime withMinute(int minute) {
        return withTime(time.withMinute(minute));
    }

    public RepublicanDateTime withSecond(int second) {
        return withTime(time.withSecond(second));
    }

    // ------------------------------------------------------------------ date arithmetic

    public RepublicanDateTime plusDays(long days) {
        return withDate(date.plusDays(days));
    }

    public RepublicanDateTime minusDays(long days) {
        return withDate(date.minusDays(days));
    }

    public RepublicanDateTime plusDecades(long decades) {
        return withDate(date.plusDecades(decades));
    }

    public RepublicanDateTime minusDecades(long decades) {
        return withDate(date.minusDecades(decades));
    }

    public RepublicanDateTime plusMonths(long months) {
        return withDate(date.plusMonths(months));
    }

    public RepublicanDateTime minusMonths(long months) {
        return withDate(date.minusMonths(months));
    }

    public RepublicanDateTime plusYears(long years) {
        return withDate(date.plusYears(years));
    }

    public RepublicanDateTime minusYears(long years) {
        return withDate(date.minusYears(years));
    }

    // ------------------------------------------------------------------ time arithmetic

    public RepublicanDateTime plusNanos(long nanos) {
        long days = Math.floorDiv(nanos, DecimalTime.NANOS_PER_DAY);
        long remainder = Math.floorMod(nanos, DecimalTime.NANOS_PER_DAY);
        long total = time.getNanoOfDay() + remainder;
        days += total / DecimalTime.NANOS_PER_DAY;
        long newNanoOfDay = total % DecimalTime.NANOS_PER_DAY;
        return new RepublicanDateTime(date.plusDays(days), DecimalTime.ofNanoOfDay(newNanoOfDay));
    }

    public RepublicanDateTime minusNanos(long nanos) {
        return plusNanos(negate(nanos));
    }

    public RepublicanDateTime plusDecimalSeconds(long seconds) {
        long addDays = Math.floorDiv(seconds, 100_000L);
        long remainder = Math.floorMod(seconds, 100_000L);
        long total = time.getSecondOfDay() + remainder;
        long days = addDays + total / 100_000L;
        int newSecondOfDay = (int) (total % 100_000L);
        DecimalTime newTime = DecimalTime.ofSecondOfDay(newSecondOfDay)
                .withNanoOfSecond(time.getNanoOfSecond());
        return new RepublicanDateTime(date.plusDays(days), newTime);
    }

    public RepublicanDateTime minusDecimalSeconds(long seconds) {
        return plusDecimalSeconds(negate(seconds));
    }

    public RepublicanDateTime plusDecimalMinutes(long minutes) {
        long addDays = Math.floorDiv(minutes, 1_000L);
        long remainder = Math.floorMod(minutes, 1_000L);
        long total = time.getSecondOfDay() + remainder * 100L;
        long days = addDays + total / 100_000L;
        int newSecondOfDay = (int) (total % 100_000L);
        DecimalTime newTime = DecimalTime.ofSecondOfDay(newSecondOfDay)
                .withNanoOfSecond(time.getNanoOfSecond());
        return new RepublicanDateTime(date.plusDays(days), newTime);
    }

    public RepublicanDateTime minusDecimalMinutes(long minutes) {
        return plusDecimalMinutes(negate(minutes));
    }

    public RepublicanDateTime plusDecimalHours(long hours) {
        long addDays = Math.floorDiv(hours, 10L);
        long remainder = Math.floorMod(hours, 10L);
        long total = time.getSecondOfDay() + remainder * 10_000L;
        long days = addDays + total / 100_000L;
        int newSecondOfDay = (int) (total % 100_000L);
        DecimalTime newTime = DecimalTime.ofSecondOfDay(newSecondOfDay)
                .withNanoOfSecond(time.getNanoOfSecond());
        return new RepublicanDateTime(date.plusDays(days), newTime);
    }

    public RepublicanDateTime minusDecimalHours(long hours) {
        return plusDecimalHours(negate(hours));
    }

    /**
     * Adds an amount expressed in the given decimal unit.
     */
    public RepublicanDateTime plus(long amountToAdd, DecimalChronoUnit unit) {
        Objects.requireNonNull(unit, "unit");
        switch (unit) {
            case SECOND:
                return plusDecimalSeconds(amountToAdd);
            case MINUTE:
                return plusDecimalMinutes(amountToAdd);
            case HOUR:
                return plusDecimalHours(amountToAdd);
            case DAY:
                return plusDays(amountToAdd);
            case DECADE:
                return plusDays(multiplyToDays(amountToAdd, 10L));
            case OLYMPIC_WEEK:
                return plusDays(multiplyToDays(amountToAdd, 5L));
            case LEAP_OLYMPIC_WEEK:
                return plusDays(multiplyToDays(amountToAdd, 6L));
            case MONTH:
                return plusDays(multiplyToDays(amountToAdd, 30L));
            case YEAR:
                return plusDays(multiplyToDays(amountToAdd, 365L));
            case LEAP_YEAR:
                return plusDays(multiplyToDays(amountToAdd, 366L));
            default:
                throw new AssertionError("Unhandled unit: " + unit);
        }
    }

    public RepublicanDateTime minus(long amountToSubtract, DecimalChronoUnit unit) {
        return plus(negate(amountToSubtract), unit);
    }

    private static long multiplyToDays(long amount, long daysPerUnit) {
        try {
            return Math.multiplyExact(amount, daysPerUnit);
        } catch (ArithmeticException ex) {
            throw new DateTimeException("Date-time overflow", ex);
        }
    }

    private static long negate(long value) {
        if (value == Long.MIN_VALUE) {
            throw new DateTimeException("Long overflow");
        }
        return -value;
    }

    // ------------------------------------------------------------------ comparison

    public boolean isBefore(RepublicanDateTime other) {
        return compareTo(other) < 0;
    }

    public boolean isAfter(RepublicanDateTime other) {
        return compareTo(other) > 0;
    }

    public boolean isEqual(RepublicanDateTime other) {
        return compareTo(other) == 0;
    }

    @Override
    public int compareTo(RepublicanDateTime other) {
        int cmp = date.compareTo(other.date);
        return cmp != 0 ? cmp : time.compareTo(other.time);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof RepublicanDateTime)) {
            return false;
        }
        RepublicanDateTime other = (RepublicanDateTime) obj;
        return date.equals(other.date) && time.equals(other.time);
    }

    @Override
    public int hashCode() {
        return 31 * date.hashCode() + time.hashCode();
    }

    // ------------------------------------------------------------------ formatting

    public String format(RepublicanDateTimeFormatter formatter) {
        return Objects.requireNonNull(formatter, "formatter").format(this);
    }

    public static RepublicanDateTime parse(CharSequence text) {
        return RepublicanDateTimeFormatter.ISO_DATE_TIME.parseDateTime(text);
    }

    public static RepublicanDateTime parse(CharSequence text, RepublicanDateTimeFormatter formatter) {
        return Objects.requireNonNull(formatter, "formatter").parseDateTime(text);
    }

    @Override
    public String toString() {
        return date.toString() + 'T' + time.toString();
    }
}
