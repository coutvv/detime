package com.lomovtsev.detime;

import java.time.DateTimeException;

/**
 * Day of a décade — the ten-day week of the French Republican calendar.
 */
public enum DayOfDecade {
    PRIMIDI(1, "Primidi"),
    DUODI(2, "Duodi"),
    TRIDI(3, "Tridi"),
    QUARTIDI(4, "Quartidi"),
    QUINTIDI(5, "Quintidi"),
    SEXTIDI(6, "Sextidi"),
    SEPTIDI(7, "Septidi"),
    OCTIDI(8, "Octidi"),
    NONIDI(9, "Nonidi"),
    DECADI(10, "Décadi");

    private static final DayOfDecade[] VALUES = values();

    private final int number;
    private final String displayName;

    DayOfDecade(int number, String displayName) {
        this.number = number;
        this.displayName = displayName;
    }

    public int getNumber() {
        return number;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static DayOfDecade of(int number) {
        if (number < 1 || number > 10) {
            throw new DateTimeException("Invalid day of decade: " + number);
        }
        return VALUES[number - 1];
    }

    @Override
    public String toString() {
        return displayName;
    }
}
