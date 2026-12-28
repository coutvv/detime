package com.lomovtsev.detime;

import org.junit.Assert;
import org.junit.Test;
import com.lomovtsev.detime.temporal.DecimalChronoUnit;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;

public class RepublicanDateTimeTest {

    @Test
    public void factoriesAndConversion() {
        RepublicanDateTime dateTime = RepublicanDateTime.of(
                RepublicanDate.of(235, 4, 8), DecimalTime.of(5, 76, 78));
        Assert.assertEquals("0235-04-08T05:76:78", dateTime.toString());
        Assert.assertEquals(RepublicanDate.of(235, 4, 8), dateTime.getDate());
        Assert.assertEquals(DecimalTime.of(5, 76, 78), dateTime.getTime());
        Assert.assertEquals(235, dateTime.getYear());
        Assert.assertEquals(RepublicanMonth.NIVOSE, dateTime.getMonth());
        Assert.assertEquals(4, dateTime.getMonthValue());
        Assert.assertEquals(8, dateTime.getDayOfMonth());
        Assert.assertEquals(98, dateTime.getDayOfYear());
        Assert.assertEquals(5, dateTime.getHour());
        Assert.assertEquals(76, dateTime.getMinute());
        Assert.assertEquals(78, dateTime.getSecond());
        Assert.assertEquals(DayOfDecade.OCTIDI, dateTime.getDayOfDecade());
        Assert.assertEquals("Fumier", dateTime.getDayName());

        LocalDateTime gregorian = LocalDateTime.of(2019, 8, 4, 12, 0);
        RepublicanDateTime converted = RepublicanDateTime.from(gregorian);
        Assert.assertEquals("0227-11-17T05:00:00", converted.toString());
        Assert.assertEquals(gregorian, converted.toLocalDateTime());

        Assert.assertEquals(converted, RepublicanDateTime.from(
                gregorian.toLocalDate(), gregorian.toLocalTime()));
        Assert.assertEquals("0227-11-17T05:00:00",
                RepublicanDateTime.of(227, 11, 17, 5, 0, 0).toString());
        Assert.assertEquals("0227-11-17T05:00:00",
                RepublicanDateTime.of(227, RepublicanMonth.THERMIDOR, 17, 5, 0, 0).toString());
    }

    @Test
    public void adjustments() {
        RepublicanDateTime dateTime = RepublicanDateTime.of(
                RepublicanDate.of(235, 4, 8), DecimalTime.of(5, 76, 78));
        Assert.assertEquals(RepublicanDate.of(236, 4, 8), dateTime.withYear(236).getDate());
        Assert.assertEquals(RepublicanMonth.NIVOSE, dateTime.withMonth(4).getMonth());
        Assert.assertEquals(RepublicanDate.of(235, 5, 8), dateTime.withMonth(5).getDate());
        Assert.assertEquals(DecimalTime.of(1, 76, 78), dateTime.withHour(1).getTime());
        Assert.assertEquals(DecimalTime.of(5, 1, 78), dateTime.withMinute(1).getTime());
        Assert.assertEquals(DecimalTime.of(5, 76, 1), dateTime.withSecond(1).getTime());
    }

    @Test
    public void timeArithmeticCarriesAcrossDays() {
        RepublicanDateTime dateTime = RepublicanDateTime.of(
                RepublicanDate.of(230, 1, 1), DecimalTime.of(9, 0, 0));
        RepublicanDateTime plusTwoHours = dateTime.plusDecimalHours(2);
        Assert.assertEquals(RepublicanDate.of(230, 1, 2), plusTwoHours.getDate());
        Assert.assertEquals(DecimalTime.of(1, 0, 0), plusTwoHours.getTime());
        Assert.assertEquals(dateTime, plusTwoHours.minusDecimalHours(2));

        RepublicanDateTime plusMinutes = RepublicanDateTime.of(
                RepublicanDate.of(230, 1, 1), DecimalTime.of(9, 99, 0)).plusDecimalMinutes(2);
        Assert.assertEquals(RepublicanDate.of(230, 1, 2), plusMinutes.getDate());
        Assert.assertEquals(DecimalTime.of(0, 1, 0), plusMinutes.getTime());

        RepublicanDateTime endOfDay = RepublicanDateTime.of(
                RepublicanDate.of(230, 1, 1), DecimalTime.of(9, 99, 99));
        Assert.assertEquals(RepublicanDate.of(230, 1, 2), endOfDay.plusDecimalSeconds(1).getDate());
        Assert.assertEquals(DecimalTime.MIDNIGHT, endOfDay.plusDecimalSeconds(1).getTime());

        RepublicanDateTime midnight = RepublicanDateTime.of(
                RepublicanDate.of(230, 1, 2), DecimalTime.MIDNIGHT);
        RepublicanDateTime previous = midnight.minusDecimalHours(1);
        Assert.assertEquals(RepublicanDate.of(230, 1, 1), previous.getDate());
        Assert.assertEquals(DecimalTime.of(9, 0, 0), previous.getTime());
        Assert.assertEquals("0230-01-02T00:00:00", midnight.toString());
    }

    @Test
    public void dateAndUnitArithmetic() {
        RepublicanDateTime dateTime = RepublicanDateTime.of(
                RepublicanDate.of(235, 4, 8), DecimalTime.of(5, 76, 78));
        Assert.assertEquals(RepublicanDate.of(235, 4, 18), dateTime.plusDecades(1).getDate());
        Assert.assertEquals(DecimalTime.of(5, 76, 78), dateTime.plusDecades(1).getTime());
        Assert.assertEquals(RepublicanDate.of(235, 5, 8), dateTime.plusMonths(1).getDate());
        Assert.assertEquals(RepublicanDate.of(236, 4, 8), dateTime.plusYears(1).getDate());
        Assert.assertEquals(RepublicanDate.of(235, 4, 9).toEpochDay(),
                dateTime.plus(1, DecimalChronoUnit.DAY).getDate().toEpochDay());
        Assert.assertEquals(RepublicanDate.of(235, 4, 18), dateTime.plus(1, DecimalChronoUnit.DECADE).getDate());
        Assert.assertEquals(dateTime, dateTime.plus(1, DecimalChronoUnit.DAY).minus(1, DecimalChronoUnit.DAY));
    }

    @Test
    public void orderingAndNow() {
        RepublicanDateTime first = RepublicanDateTime.of(
                RepublicanDate.of(235, 4, 8), DecimalTime.of(5, 0, 0));
        RepublicanDateTime second = first.withMinute(1);
        Assert.assertTrue(first.isBefore(second));
        Assert.assertTrue(second.isAfter(first));
        Assert.assertTrue(first.isEqual(first.withTime(DecimalTime.of(5, 0, 0))));
        Assert.assertEquals(-1, first.compareTo(second));
        Assert.assertEquals(first.hashCode(), first.withMinute(0).hashCode());
        Assert.assertNotEquals(first, second);

        Clock fixed = Clock.fixed(Instant.parse("2019-08-04T12:00:00Z"), ZoneOffset.UTC);
        Assert.assertEquals("0227-11-17T05:00:00", RepublicanDateTime.now(fixed).toString());
    }
}
