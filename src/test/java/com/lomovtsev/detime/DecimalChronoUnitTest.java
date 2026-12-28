package com.lomovtsev.detime;

import org.junit.Assert;
import org.junit.Test;
import com.lomovtsev.detime.temporal.DecimalChronoUnit;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class DecimalChronoUnitTest {

    @Test
    public void durations() {
        Assert.assertEquals(Duration.ofMillis(864), DecimalChronoUnit.SECOND.getDuration());
        Assert.assertEquals(Duration.ofMillis(86_400), DecimalChronoUnit.MINUTE.getDuration());
        Assert.assertEquals(Duration.ofSeconds(8_640), DecimalChronoUnit.HOUR.getDuration());
        Assert.assertEquals(Duration.ofDays(1), DecimalChronoUnit.DAY.getDuration());
        Assert.assertEquals(Duration.ofDays(10), DecimalChronoUnit.DECADE.getDuration());
        Assert.assertEquals(Duration.ofDays(30), DecimalChronoUnit.MONTH.getDuration());
        Assert.assertEquals(Duration.ofDays(5), DecimalChronoUnit.OLYMPIC_WEEK.getDuration());
        Assert.assertEquals(Duration.ofDays(6), DecimalChronoUnit.LEAP_OLYMPIC_WEEK.getDuration());
        Assert.assertEquals(Duration.ofDays(365), DecimalChronoUnit.YEAR.getDuration());
        Assert.assertEquals(Duration.ofDays(366), DecimalChronoUnit.LEAP_YEAR.getDuration());

        Assert.assertEquals(Duration.ofHours(2).plusMinutes(24),
                Duration.of(1, DecimalChronoUnit.HOUR));
    }

    @Test
    public void flags() {
        Assert.assertTrue(DecimalChronoUnit.SECOND.isTimeBased());
        Assert.assertFalse(DecimalChronoUnit.SECOND.isDateBased());
        Assert.assertFalse(DecimalChronoUnit.SECOND.isDurationEstimated());
        Assert.assertTrue(DecimalChronoUnit.DAY.isDateBased());
        Assert.assertFalse(DecimalChronoUnit.DAY.isTimeBased());
        Assert.assertTrue(DecimalChronoUnit.YEAR.isDurationEstimated());
    }

    @Test
    public void interoperabilityWithJavaTime() {
        Assert.assertEquals(LocalTime.of(2, 24),
                LocalTime.of(0, 0).plus(1, DecimalChronoUnit.HOUR));
        Assert.assertEquals(LocalDate.of(2020, 1, 11),
                LocalDate.of(2020, 1, 1).plus(1, DecimalChronoUnit.DECADE));
        Assert.assertEquals(LocalTime.of(0, 0, 0, 864_000_000),
                LocalTime.of(0, 0).plus(1, DecimalChronoUnit.SECOND));
        Assert.assertEquals(1, DecimalChronoUnit.SECOND.between(
                LocalTime.of(0, 0), LocalTime.of(0, 0, 0, 864_000_000)));
        Assert.assertEquals(1, DecimalChronoUnit.HOUR.between(
                LocalTime.of(0, 0), LocalTime.of(2, 24)));
        Assert.assertEquals(2, DecimalChronoUnit.DAY.between(
                LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 3)));
        Assert.assertEquals(3, DecimalChronoUnit.DECADE.between(
                LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 31)));
    }
}
