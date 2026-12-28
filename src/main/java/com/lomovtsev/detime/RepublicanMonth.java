package com.lomovtsev.detime;

import com.lomovtsev.detime.names.DayOfOlympicWeek;
import com.lomovtsev.detime.names.monthday.DayOfBrumaire;
import com.lomovtsev.detime.names.monthday.DayOfFloreal;
import com.lomovtsev.detime.names.monthday.DayOfFrimaire;
import com.lomovtsev.detime.names.monthday.DayOfFructidor;
import com.lomovtsev.detime.names.monthday.DayOfGerminal;
import com.lomovtsev.detime.names.monthday.DayOfMessidor;
import com.lomovtsev.detime.names.monthday.DayOfNivose;
import com.lomovtsev.detime.names.monthday.DayOfPluviose;
import com.lomovtsev.detime.names.monthday.DayOfPrairial;
import com.lomovtsev.detime.names.monthday.DayOfThermidor;
import com.lomovtsev.detime.names.monthday.DayOfVendemiaire;
import com.lomovtsev.detime.names.monthday.DayOfVentose;
import com.lomovtsev.detime.names.monthday.RepublicanDay;

import java.time.DateTimeException;

/**
 * Month of the French Republican calendar.
 * <p>
 * A year has twelve 30-day months followed by the five or six complementary days
 * ({@link #SANS_CULOTTIDES}).
 */
public enum RepublicanMonth {
    VENDEMIAIRE(1, "Vendémiaire", "Vend"),
    BRUMAIRE(2, "Brumaire", "Brum"),
    FRIMAIRE(3, "Frimaire", "Frim"),
    NIVOSE(4, "Nivôse", "Niv"),
    PLUVIOSE(5, "Pluviôse", "Pluv"),
    VENTOSE(6, "Ventôse", "Vent"),
    GERMINAL(7, "Germinal", "Germ"),
    FLOREAL(8, "Floréal", "Flor"),
    PRAIRIAL(9, "Prairial", "Prai"),
    MESSIDOR(10, "Messidor", "Mess"),
    THERMIDOR(11, "Thermidor", "Ther"),
    FRUCTIDOR(12, "Fructidor", "Fruc"),
    SANS_CULOTTIDES(13, "Sans-culottides", "Sans-cul");

    private static final RepublicanMonth[] VALUES = values();
    private static final int DAYS_IN_REGULAR_MONTH = 30;

    private final int number;
    private final String displayName;
    private final String shortName;

    RepublicanMonth(int number, String displayName, String shortName) {
        this.number = number;
        this.displayName = displayName;
        this.shortName = shortName;
    }

    /**
     * Month number from 1 (Vendémiaire) to 13 (complementary days).
     */
    public int getNumber() {
        return number;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getShortName() {
        return shortName;
    }

    public boolean isComplementary() {
        return this == SANS_CULOTTIDES;
    }

    /**
     * Length of this month in the given year.
     */
    public int length(int year) {
        return length(RepublicanDate.isLeapYear(year));
    }

    /**
     * Length of this month for the given year leapness.
     */
    public int length(boolean leapYear) {
        if (this != SANS_CULOTTIDES) {
            return DAYS_IN_REGULAR_MONTH;
        }
        return leapYear ? 6 : 5;
    }

    /**
     * Returns the named day for the given day-of-month.
     */
    public RepublicanDay dayOfMonth(int dayOfMonth) {
        int max = this == SANS_CULOTTIDES ? 6 : DAYS_IN_REGULAR_MONTH;
        if (dayOfMonth < 1 || dayOfMonth > max) {
            throw new DateTimeException("Invalid day-of-month " + dayOfMonth + " for month " + displayName);
        }
        int index = dayOfMonth - 1;
        switch (this) {
            case VENDEMIAIRE:
                return DayOfVendemiaire.values()[index];
            case BRUMAIRE:
                return DayOfBrumaire.values()[index];
            case FRIMAIRE:
                return DayOfFrimaire.values()[index];
            case NIVOSE:
                return DayOfNivose.values()[index];
            case PLUVIOSE:
                return DayOfPluviose.values()[index];
            case VENTOSE:
                return DayOfVentose.values()[index];
            case GERMINAL:
                return DayOfGerminal.values()[index];
            case FLOREAL:
                return DayOfFloreal.values()[index];
            case PRAIRIAL:
                return DayOfPrairial.values()[index];
            case MESSIDOR:
                return DayOfMessidor.values()[index];
            case THERMIDOR:
                return DayOfThermidor.values()[index];
            case FRUCTIDOR:
                return DayOfFructidor.values()[index];
            case SANS_CULOTTIDES:
                return DayOfOlympicWeek.values()[index];
            default:
                throw new AssertionError("Unhandled month: " + this);
        }
    }

    /**
     * Returns the month for the given number from 1 to 13.
     */
    public static RepublicanMonth of(int month) {
        if (month < 1 || month > 13) {
            throw new DateTimeException("Invalid Republican month: " + month);
        }
        return VALUES[month - 1];
    }

    @Override
    public String toString() {
        return displayName;
    }
}
