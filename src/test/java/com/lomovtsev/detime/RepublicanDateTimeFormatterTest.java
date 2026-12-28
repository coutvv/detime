package com.lomovtsev.detime;

import org.junit.Assert;
import org.junit.Test;
import com.lomovtsev.detime.format.RepublicanDateTimeFormatter;
import com.lomovtsev.detime.names.monthday.DayOfVendemiaire;

import java.time.format.DateTimeParseException;

public class RepublicanDateTimeFormatterTest {

    @Test
    public void isoDateFormatAndParse() {
        RepublicanDate date = RepublicanDate.of(1, 1, 1);
        Assert.assertEquals("0001-01-01", RepublicanDateTimeFormatter.ISO_DATE.format(date));
        Assert.assertEquals(date, RepublicanDate.parse("0001-01-01"));
        Assert.assertEquals("0235-04-08",
                RepublicanDateTimeFormatter.ISO_DATE.format(RepublicanDate.of(235, 4, 8)));
        Assert.assertEquals(RepublicanDate.of(235, 4, 8),
                RepublicanDate.parse("0235-04-08"));
        Assert.assertEquals(date, RepublicanDate.parse(date.toString()));
    }

    @Test
    public void frenchDateFormatAndParse() {
        RepublicanDate date = RepublicanDate.from(java.time.LocalDate.of(2026, 12, 28));
        Assert.assertEquals("8 Nivôse 235",
                date.format(RepublicanDateTimeFormatter.FRENCH_DATE));
        Assert.assertEquals(date,
                RepublicanDate.parse("8 Nivôse 235", RepublicanDateTimeFormatter.FRENCH_DATE));
        Assert.assertEquals(date,
                RepublicanDate.parse("8 Nivose 235", RepublicanDateTimeFormatter.FRENCH_DATE));
        Assert.assertEquals(date,
                RepublicanDate.parse("8 NIVÔSE 235", RepublicanDateTimeFormatter.FRENCH_DATE));
        Assert.assertEquals("Raisin, 1 Vendémiaire 1",
                RepublicanDate.of(1, 1, 1).format(RepublicanDateTimeFormatter.FRENCH_RURAL_DATE));
        Assert.assertEquals("Fumier, 8 Nivôse 235",
                date.format(RepublicanDateTimeFormatter.FRENCH_RURAL_DATE));
        Assert.assertEquals(date,
                RepublicanDate.parse("Fumier, 8 Nivose 235",
                        RepublicanDateTimeFormatter.FRENCH_RURAL_DATE));
    }

    @Test
    public void complementaryDayFormatting() {
        RepublicanDate date = RepublicanDate.of(227, 13, 1);
        Assert.assertEquals("1 Sans-culottides 227",
                date.format(RepublicanDateTimeFormatter.FRENCH_DATE));
        Assert.assertEquals(date, RepublicanDate.parse("1 Sans-culottides 227",
                RepublicanDateTimeFormatter.FRENCH_DATE));
        Assert.assertEquals("La Fête de la Vertu, 1 Sans-culottides 227",
                date.format(RepublicanDateTimeFormatter.FRENCH_RURAL_DATE));
        Assert.assertEquals(date, RepublicanDate.parse("La Fête de la Vertu, 1 Sans-culottides 227",
                RepublicanDateTimeFormatter.FRENCH_RURAL_DATE));
        try {
            RepublicanDateTimeFormatter.ofPattern("E").format(date);
            Assert.fail("Complementary days have no décade day");
        } catch (java.time.DateTimeException expected) {
            // expected
        }
    }

    @Test
    public void customDatePatterns() {
        RepublicanDate date = RepublicanDate.of(235, 4, 8);
        RepublicanDateTimeFormatter decadeFormatter =
                RepublicanDateTimeFormatter.ofPattern("E d MMMM u");
        Assert.assertEquals("Octidi 8 Nivôse 235", date.format(decadeFormatter));
        Assert.assertEquals(date, RepublicanDate.parse("Octidi 8 Nivose 235", decadeFormatter));

        RepublicanDateTimeFormatter shortMonthFormatter =
                RepublicanDateTimeFormatter.ofPattern("d MMM u");
        Assert.assertEquals("8 Niv 235", date.format(shortMonthFormatter));
        Assert.assertEquals(date, RepublicanDate.parse("8 niv 235", shortMonthFormatter));

        RepublicanDateTimeFormatter dayOfYearFormatter =
                RepublicanDateTimeFormatter.ofPattern("uuuu-DDD");
        Assert.assertEquals("0235-098", date.format(dayOfYearFormatter));
        Assert.assertEquals(date, RepublicanDate.parse("0235-098", dayOfYearFormatter));

        RepublicanDateTimeFormatter ruralOnlyFormatter =
                RepublicanDateTimeFormatter.ofPattern("N u");
        Assert.assertEquals("Fumier 235", date.format(ruralOnlyFormatter));
        Assert.assertEquals(date, RepublicanDate.parse("Fumier 235", ruralOnlyFormatter));

        RepublicanDateTimeFormatter quotedFormatter =
                RepublicanDateTimeFormatter.ofPattern("'An' u, 'le' d MMMM");
        Assert.assertEquals("An 235, le 8 Nivôse", date.format(quotedFormatter));
        Assert.assertEquals(date,
                RepublicanDate.parse("An 235, le 8 Nivose", quotedFormatter));

        RepublicanDateTimeFormatter monthNumberFormatter =
                RepublicanDateTimeFormatter.ofPattern("uuuu-M-d");
        Assert.assertEquals("0235-4-8", date.format(monthNumberFormatter));
        Assert.assertEquals(date, RepublicanDate.parse("0235-4-8", monthNumberFormatter));
    }

    @Test
    public void timeFormatAndParse() {
        DecimalTime time = DecimalTime.of(5, 76, 78);
        Assert.assertEquals("05:76:78", time.format(RepublicanDateTimeFormatter.ISO_TIME));
        Assert.assertEquals(time, DecimalTime.parse("05:76:78"));

        DecimalTime fractional = DecimalTime.of(5, 76, 78, 432_000_000);
        Assert.assertEquals("05:76:78.5",
                fractional.format(RepublicanDateTimeFormatter.ISO_TIME));
        Assert.assertEquals(fractional, DecimalTime.parse("05:76:78.5"));

        RepublicanDateTimeFormatter fixedFraction =
                RepublicanDateTimeFormatter.ofPattern("HH:mm:ss.SSS");
        Assert.assertEquals("05:76:78.500", fractional.format(fixedFraction));
        Assert.assertEquals(fractional, DecimalTime.parse("05:76:78.500", fixedFraction));

        RepublicanDateTimeFormatter unpadded =
                RepublicanDateTimeFormatter.ofPattern("H:m:s");
        Assert.assertEquals("5:76:78", time.format(unpadded));
        Assert.assertEquals(time, DecimalTime.parse("5:76:78", unpadded));

        RepublicanDateTimeFormatter timeWithLiterals =
                RepublicanDateTimeFormatter.ofPattern("'à' HH 'h' mm");
        Assert.assertEquals("à 05 h 76", time.format(timeWithLiterals));
        Assert.assertEquals(DecimalTime.of(5, 76, 0),
                DecimalTime.parse("à 05 h 76", timeWithLiterals));
    }

    @Test
    public void dateTimeFormatAndParse() {
        RepublicanDateTime dateTime = RepublicanDateTime.of(
                RepublicanDate.of(235, 4, 8), DecimalTime.of(5, 76, 78));
        Assert.assertEquals("0235-04-08T05:76:78",
                dateTime.format(RepublicanDateTimeFormatter.ISO_DATE_TIME));
        Assert.assertEquals(dateTime, RepublicanDateTime.parse("0235-04-08T05:76:78"));
        Assert.assertEquals("8 Nivôse 235 05:76:78",
                dateTime.format(RepublicanDateTimeFormatter.FRENCH_DATE_TIME));
        Assert.assertEquals(dateTime,
                RepublicanDateTime.parse("8 Nivose 235 05:76:78",
                        RepublicanDateTimeFormatter.FRENCH_DATE_TIME));

        RepublicanDateTime fractional = dateTime.withTime(
                DecimalTime.of(5, 76, 78, 432_000_000));
        Assert.assertEquals("0235-04-08T05:76:78.5", fractional.toString());
        Assert.assertEquals(fractional,
                RepublicanDateTime.parse("0235-04-08T05:76:78.5"));
        Assert.assertEquals("8 Nivôse 235 05:76:78.5",
                fractional.format(RepublicanDateTimeFormatter.FRENCH_DATE_TIME));
        Assert.assertEquals(fractional, RepublicanDateTime.parse("8 Nivose 235 05:76:78.5",
                RepublicanDateTimeFormatter.FRENCH_DATE_TIME));
    }

    @Test
    public void patternValidation() {
        assertIllegalPattern("uuuu-MM-dd Z");
        assertIllegalPattern("'unterminated");
        assertIllegalPattern("uuuu-[MM");
        assertIllegalPattern("uuuu-MM]");
        assertIllegalPattern("HH:mm:ss.SSSSSSSSSS");
        assertIllegalPattern("HH:mm:ss.ff");
        Assert.assertEquals("uuuu-MM-dd",
                RepublicanDateTimeFormatter.ofPattern("uuuu-MM-dd").getPattern());
        Assert.assertEquals("uuuu-MM-dd",
                RepublicanDateTimeFormatter.ofPattern("uuuu-MM-dd").toString());
        Assert.assertEquals("''",
                RepublicanDateTimeFormatter.ofPattern("''").getPattern());
    }

    @Test
    public void invalidParsing() {
        assertParseFails(() -> RepublicanDate.parse("0235-14-01"));
        assertParseFails(() -> RepublicanDate.parse("0001-13-06"));
        assertParseFails(() -> RepublicanDate.parse("not-a-date"));
        assertParseFails(() -> RepublicanDate.parse("0235-04-08extra"));
        assertParseFails(() -> RepublicanDate.parse("8 Nivose",
                RepublicanDateTimeFormatter.FRENCH_DATE));
        assertParseFails(() -> RepublicanDate.parse("8 Nivose 235",
                RepublicanDateTimeFormatter.ISO_DATE));
        assertParseFails(() -> DecimalTime.parse("10:00:00"));
        assertParseFails(() -> DecimalTime.parse("05:00"));
        assertParseFails(() -> DecimalTime.parse("05:00:00."));
        assertParseFails(() -> DecimalTime.parse("05:00:00.1234567890"));
        assertParseFails(() -> DecimalTime.parse("05:00:00.500",
                RepublicanDateTimeFormatter.ofPattern("HH:mm:ss.SS")));
        assertParseFails(() -> RepublicanDateTime.parse("0235-04-08"));
        assertParseFails(() -> RepublicanDateTime.parse("0235-04-08T05:00:00z"));
    }

    @Test
    public void runtimeFormattingErrors() {
        try {
            RepublicanDateTimeFormatter.ISO_TIME.format(RepublicanDate.of(235, 4, 8));
            Assert.fail("ISO_TIME requires a time");
        } catch (java.time.DateTimeException expected) {
            // expected
        }
        try {
            RepublicanDateTimeFormatter.ISO_DATE.format(DecimalTime.NOON);
            Assert.fail("ISO_DATE requires a date");
        } catch (java.time.DateTimeException expected) {
            // expected
        }
    }

    @Test
    public void displayNames() {
        Assert.assertEquals("Pomme de terre",
                DayOfVendemiaire.POMME_DE_TERRE.getDisplayName());
        Assert.assertEquals("Baton d'or",
                com.lomovtsev.detime.names.monthday.DayOfFloreal.BATON_D_OR.getDisplayName());
        Assert.assertEquals("Primidi", DayOfDecade.PRIMIDI.getDisplayName());
        Assert.assertEquals("Décadi", DayOfDecade.DECADI.getDisplayName());
        Assert.assertEquals("Vendémiaire", RepublicanMonth.VENDEMIAIRE.getDisplayName());
        Assert.assertEquals("Sans-culottides", RepublicanMonth.SANS_CULOTTIDES.getDisplayName());
        Assert.assertEquals("Vend", RepublicanMonth.VENDEMIAIRE.getShortName());
        Assert.assertEquals(DayOfDecade.OCTIDI, DayOfDecade.of(8));

        for (RepublicanMonth month : RepublicanMonth.values()) {
            if (month.isComplementary()) {
                continue;
            }
            Assert.assertEquals(30, month.length(false));
            for (int day = 1; day <= 30; day++) {
                Assert.assertNotNull(month.dayOfMonth(day));
            }
        }
    }

    private static void assertIllegalPattern(String pattern) {
        try {
            RepublicanDateTimeFormatter.ofPattern(pattern);
            Assert.fail("Expected IllegalArgumentException for pattern: " + pattern);
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    private static void assertParseFails(Runnable action) {
        try {
            action.run();
            Assert.fail("Expected DateTimeParseException");
        } catch (DateTimeParseException expected) {
            // expected
        }
    }
}
