package com.lomovtsev.detime.temporal;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalUnit;
import java.util.Objects;

/**
 * Units of French Revolutionary decimal time and calendar.
 * <p>
 * One decimal day is divided into 10 decimal hours, each hour into
 * 100 decimal minutes and each minute into 100 decimal seconds.
 * Therefore one decimal second is 0.864 SI seconds, one decimal hour is
 * 2.4 conventional hours, and a decimal day is still 24 conventional hours.
 */
public enum DecimalChronoUnit implements TemporalUnit {

    /**
     * 1 decimal second = 0.864 SI seconds.
     */
    SECOND("decimal second", Duration.ofNanos(864_000_000L), false, false),

    /**
     * 100 decimal seconds = 86.4 SI seconds.
     */
    MINUTE("decimal minute", Duration.ofMillis(86_400L), false, false),

    /**
     * 100 decimal minutes = 8640 SI seconds = 2.4 conventional hours.
     */
    HOUR("decimal hour", Duration.ofSeconds(8_640L), false, false),

    /**
     * 10 decimal hours = 24 conventional hours.
     */
    DAY("day", Duration.ofDays(1), true, false),

    /**
     * 10 days — the Republican ten-day week.
     */
    DECADE("décade", Duration.ofDays(10), true, false),

    /**
     * 3 décades = 30 days.
     */
    MONTH("month", Duration.ofDays(30), true, false),

    /**
     * 5 complementary days at the end of a common year.
     */
    OLYMPIC_WEEK("olympic week", Duration.ofDays(5), true, false),

    /**
     * 6 complementary days at the end of a leap year.
     */
    LEAP_OLYMPIC_WEEK("leap olympic week", Duration.ofDays(6), true, false),

    /**
     * Nominal common year: 12 months plus 5 complementary days = 365 days.
     */
    YEAR("common year", Duration.ofDays(365), true, true),

    /**
     * Nominal leap year: 12 months plus 6 complementary days = 366 days.
     */
    LEAP_YEAR("leap year", Duration.ofDays(366), true, true);

    private final String displayName;
    private final Duration duration;
    private final boolean dateBased;
    private final boolean estimated;

    DecimalChronoUnit(String displayName, Duration duration, boolean dateBased, boolean estimated) {
        this.displayName = displayName;
        this.duration = duration;
        this.dateBased = dateBased;
        this.estimated = estimated;
    }

    @Override
    public Duration getDuration() {
        return duration;
    }

    @Override
    public boolean isDurationEstimated() {
        return estimated;
    }

    @Override
    public boolean isDateBased() {
        return dateBased;
    }

    @Override
    public boolean isTimeBased() {
        return !dateBased;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R extends Temporal> R addTo(R temporal, long amount) {
        Objects.requireNonNull(temporal, "temporal");
        if (dateBased) {
            long days = Math.multiplyExact(amount, duration.toDays());
            return (R) temporal.plus(days, ChronoUnit.DAYS);
        }
        return (R) temporal.plus(duration.multipliedBy(amount));
    }

    @Override
    public long between(Temporal temporal1Inclusive, Temporal temporal2Exclusive) {
        Objects.requireNonNull(temporal1Inclusive, "temporal1Inclusive");
        Objects.requireNonNull(temporal2Exclusive, "temporal2Exclusive");
        if (dateBased) {
            return ChronoUnit.DAYS.between(temporal1Inclusive, temporal2Exclusive) / duration.toDays();
        }
        return ChronoUnit.NANOS.between(temporal1Inclusive, temporal2Exclusive) / duration.toNanos();
    }

    @Override
    public String toString() {
        return displayName;
    }
}
