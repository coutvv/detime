package com.lomovtsev.detime;

import org.junit.Assert;
import org.junit.Test;
import com.lomovtsev.detime.names.DayOfOlympicWeek;
import com.lomovtsev.detime.names.monthday.DayOfNivose;
import com.lomovtsev.detime.names.monthday.DayOfThermidor;
import com.lomovtsev.detime.names.monthday.DayOfVendemiaire;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.time.temporal.UnsupportedTemporalTypeException;

public class RepublicanDateTest {

    @Test
    public void epochIsFirstVendemiaireYearOne() {
        RepublicanDate date = RepublicanDate.from(LocalDate.of(1792, 9, 22));
        Assert.assertEquals(1, date.getYear());
        Assert.assertEquals(RepublicanMonth.VENDEMIAIRE, date.getMonth());
        Assert.assertEquals(1, date.getMonthValue());
        Assert.assertEquals(1, date.getDayOfMonth());
        Assert.assertEquals(1, date.getDayOfYear());
        Assert.assertEquals("0001-01-01", date.toString());
        Assert.assertEquals("Vendémiaire", date.getMonthName());
        Assert.assertEquals("Raisin", date.getDayName());
        Assert.assertEquals(DayOfVendemiaire.RAISIN, date.getRuralDay());
        Assert.assertEquals(DayOfDecade.PRIMIDI, date.getDayOfDecade());
    }

    @Test
    public void knownHistoricalDates() {
        RepublicanDate date = RepublicanDate.from(LocalDate.of(2019, 8, 4));
        Assert.assertEquals("0227-11-17", date.toString());
        Assert.assertEquals(RepublicanMonth.THERMIDOR, date.getMonth());
        Assert.assertEquals("Thermidor", date.getMonthName());
        Assert.assertEquals(DayOfThermidor.LIN, date.getRuralDay());
        Assert.assertEquals("Lin", date.getDayName());
        Assert.assertEquals(DayOfDecade.SEPTIDI, date.getDayOfDecade());

        Assert.assertEquals("0228-01-01",
                RepublicanDate.from(LocalDate.of(2019, 9, 22)).toString());
        Assert.assertEquals("0235-04-08",
                RepublicanDate.from(LocalDate.of(2026, 12, 28)).toString());
    }

    @Test
    public void complementaryDays() {
        RepublicanDate date = RepublicanDate.from(LocalDate.of(2019, 9, 17));
        Assert.assertEquals("0227-13-01", date.toString());
        Assert.assertEquals(RepublicanMonth.SANS_CULOTTIDES, date.getMonth());
        Assert.assertTrue(date.isComplementaryDay());
        Assert.assertEquals("Sans-culottides", date.getMonthName());
        Assert.assertEquals(DayOfOlympicWeek.LA_FETE_DE_LA_VERTU, date.getRuralDay());
        Assert.assertEquals("La Fête de la Vertu", date.getDayName());
        Assert.assertEquals(5, date.lengthOfMonth());
        try {
            date.getDayOfDecade();
            Assert.fail("Complementary days do not belong to a décade");
        } catch (DateTimeException expected) {
            // expected
        }
        Assert.assertEquals("0227-13-05",
                RepublicanDate.from(LocalDate.of(2019, 9, 21)).toString());
        try {
            RepublicanDate.of(227, 13, 6);
            Assert.fail("Year 227 is not a leap year");
        } catch (DateTimeException expected) {
            // expected
        }
    }

    @Test
    public void reformedLeapYearRule() {
        Assert.assertFalse(RepublicanDate.isLeapYear(3));
        Assert.assertTrue(RepublicanDate.isLeapYear(4));
        Assert.assertFalse(RepublicanDate.isLeapYear(100));
        Assert.assertTrue(RepublicanDate.isLeapYear(400));
        Assert.assertFalse(RepublicanDate.isLeapYear(4000));
        Assert.assertFalse(RepublicanDate.isLeapYear(235));
        Assert.assertTrue(RepublicanDate.isLeapYear(236));
        Assert.assertEquals(365, RepublicanDate.lengthOfYear(1));
        Assert.assertEquals(366, RepublicanDate.lengthOfYear(4));
        Assert.assertEquals(6, RepublicanMonth.SANS_CULOTTIDES.length(4));
        Assert.assertEquals(5, RepublicanMonth.SANS_CULOTTIDES.length(3));

        RepublicanDate leapDay = RepublicanDate.of(4, RepublicanMonth.SANS_CULOTTIDES, 6);
        Assert.assertEquals(366, leapDay.getDayOfYear());
        Assert.assertEquals(leapDay, RepublicanDate.ofYearDay(4, 366));
        Assert.assertEquals(leapDay, RepublicanDate.of(4, 13, 6));
        Assert.assertEquals(LocalDate.of(1796, 9, 21), leapDay.toLocalDate());
        Assert.assertEquals(leapDay, RepublicanDate.from(LocalDate.of(1796, 9, 21)));
        Assert.assertEquals(RepublicanDate.of(400, 13, 6),
                RepublicanDate.from(RepublicanDate.of(400, 13, 6).toLocalDate()));
        Assert.assertEquals(RepublicanDate.of(4000, 13, 5),
                RepublicanDate.from(RepublicanDate.of(4000, 13, 5).toLocalDate()));
        try {
            RepublicanDate.of(4000, 13, 6);
            Assert.fail("Year 4000 must be common");
        } catch (DateTimeException expected) {
            // expected
        }
    }

    @Test
    public void conversionRoundTripOverManyDays() {
        LocalDate gregorian = LocalDate.of(1792, 9, 22);
        RepublicanDate republican = RepublicanDate.of(1, 1, 1);
        for (int i = 0; i < 10_000; i++) {
            Assert.assertEquals(republican, RepublicanDate.from(gregorian));
            Assert.assertEquals(gregorian, republican.toLocalDate());
            Assert.assertEquals(gregorian.toEpochDay(), republican.toEpochDay());
            Assert.assertEquals(republican, RepublicanDate.ofEpochDay(gregorian.toEpochDay()));
            gregorian = gregorian.plusDays(1);
            republican = republican.plusDays(1);
        }
    }

    @Test
    public void invalidDatesAndBeforeEpoch() {
        assertThrows(() -> RepublicanDate.of(0, 1, 1));
        assertThrows(() -> RepublicanDate.of(-1, 1, 1));
        assertThrows(() -> RepublicanDate.of(1, 0, 1));
        assertThrows(() -> RepublicanDate.of(1, 14, 1));
        assertThrows(() -> RepublicanDate.of(1, 1, 0));
        assertThrows(() -> RepublicanDate.of(1, 1, 31));
        assertThrows(() -> RepublicanDate.of(1, 13, 6));
        assertThrows(() -> RepublicanDate.ofYearDay(1, 366));
        assertThrows(() -> RepublicanDate.ofYearDay(1, 0));
        assertThrows(() -> RepublicanDate.from(LocalDate.of(1792, 9, 21)));
        assertThrows(() -> RepublicanDate.ofEpochDay(LocalDate.of(1792, 9, 21).toEpochDay()));
    }

    @Test
    public void plusAndMinusArithmetic() {
        Assert.assertEquals("0002-01-01", RepublicanDate.of(1, 1, 1).plusDays(365).toString());
        Assert.assertEquals("0001-13-01",
                RepublicanDate.of(1, RepublicanMonth.FRUCTIDOR, 30).plusDays(1).toString());
        Assert.assertEquals("0005-01-01",
                RepublicanDate.of(4, 13, 6).plusDays(1).toString());
        Assert.assertEquals("0001-01-01", RepublicanDate.of(1, 2, 1).minusDays(30).toString());
        Assert.assertEquals("0001-02-30",
                RepublicanDate.of(1, 1, 30).plusMonths(1).toString());
        Assert.assertEquals("0001-13-05",
                RepublicanDate.of(1, 12, 30).plusMonths(1).toString());
        Assert.assertEquals("0004-13-06",
                RepublicanDate.of(4, 12, 30).plusMonths(1).toString());
        Assert.assertEquals("0002-01-01",
                RepublicanDate.of(1, 13, 1).plusMonths(1).toString());
        Assert.assertEquals("0005-13-05",
                RepublicanDate.of(4, 13, 6).plusYears(1).toString());
        Assert.assertEquals("0004-01-01", RepublicanDate.of(1, 1, 1).plusYears(3).toString());
        Assert.assertEquals("0001-01-11",
                RepublicanDate.of(1, 1, 1).plusDecades(1).toString());
        Assert.assertEquals("0001-01-01",
                RepublicanDate.of(1, 1, 11).minusDecades(1).toString());
        Assert.assertEquals("0001-13-05",
                RepublicanDate.of(1, 1, 30).withMonth(RepublicanMonth.SANS_CULOTTIDES).toString());
        Assert.assertEquals("0004-13-06",
                RepublicanDate.of(4, 1, 30).withMonth(13).withDayOfMonth(6).toString());
        Assert.assertEquals("0005-13-05",
                RepublicanDate.of(4, 13, 6).withYear(5).toString());
        assertThrows(() -> RepublicanDate.of(1, 1, 1).minusDays(1));
        assertThrows(() -> RepublicanDate.of(1, 1, 1).minusMonths(1));
    }

    @Test
    public void untilCalculations() {
        RepublicanDate start = RepublicanDate.of(1, 1, 1);
        RepublicanDate nextMonth = RepublicanDate.of(1, 2, 1);
        Assert.assertEquals(30, start.until(nextMonth, ChronoUnit.DAYS));
        Assert.assertEquals(4, start.until(nextMonth, ChronoUnit.WEEKS));
        Assert.assertEquals(1, start.until(nextMonth, ChronoUnit.MONTHS));
        Assert.assertEquals(0, start.until(nextMonth, ChronoUnit.YEARS));
        Assert.assertEquals(365, start.until(RepublicanDate.of(2, 1, 1), ChronoUnit.DAYS));
        Assert.assertEquals(1, start.until(RepublicanDate.of(2, 1, 1), ChronoUnit.YEARS));
        Assert.assertEquals(366,
                RepublicanDate.of(4, 1, 1).until(RepublicanDate.of(5, 1, 1), ChronoUnit.DAYS));

        Assert.assertEquals(-30, nextMonth.until(start, ChronoUnit.DAYS));
        Assert.assertEquals(-1, nextMonth.until(start, ChronoUnit.MONTHS));
        Assert.assertEquals(0, RepublicanDate.of(1, 1, 30)
                .until(RepublicanDate.of(1, 2, 29), ChronoUnit.MONTHS));
        try {
            start.until(nextMonth, ChronoUnit.HOURS);
            Assert.fail("HOURS is not a date unit");
        } catch (UnsupportedTemporalTypeException expected) {
            // expected
        }
    }

    @Test
    public void comparisonAndNow() {
        RepublicanDate first = RepublicanDate.of(235, 4, 8);
        RepublicanDate second = RepublicanDate.of(235, 4, 9);
        Assert.assertTrue(first.isBefore(second));
        Assert.assertTrue(second.isAfter(first));
        Assert.assertTrue(first.isEqual(RepublicanDate.of(235, 4, 8)));
        Assert.assertEquals(-1, first.compareTo(second));
        Assert.assertNotEquals(first, second);
        Assert.assertEquals(first.hashCode(), RepublicanDate.of(235, 4, 8).hashCode());

        Clock fixed = Clock.fixed(Instant.parse("2019-08-04T12:00:00Z"), ZoneOffset.UTC);
        Assert.assertEquals("0227-11-17", RepublicanDate.now(fixed).toString());
    }

    private static void assertThrows(Runnable action) {
        try {
            action.run();
            Assert.fail("Expected DateTimeException");
        } catch (DateTimeException expected) {
            // expected
        }
    }
}
