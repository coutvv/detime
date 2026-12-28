package com.lomovtsev.detime.app;

import com.lomovtsev.detime.DecimalTime;
import com.lomovtsev.detime.RepublicanDate;
import com.lomovtsev.detime.format.RepublicanDateTimeFormatter;
import com.lomovtsev.detime.temporal.DecimalChronoUnit;

import java.time.ZonedDateTime;

/**
 * Simple terminal clock showing the French Republican date and decimal time.
 */
public final class DeClock {

    private DeClock() {
    }

    public static void main(String[] args) throws InterruptedException {
        RepublicanDateTimeFormatter dateFormatter = RepublicanDateTimeFormatter.FRENCH_DATE;
        RepublicanDateTimeFormatter timeFormatter =
                RepublicanDateTimeFormatter.ofPattern("HH:mm:ss");
        while (true) {
            ZonedDateTime now = ZonedDateTime.now();
            RepublicanDate date = RepublicanDate.from(now.toLocalDate());
            DecimalTime time = DecimalTime.from(now.toLocalTime());
            System.out.println(date.format(dateFormatter) + "  " + time.format(timeFormatter));
            Thread.sleep(DecimalChronoUnit.SECOND.getDuration().toMillis());
        }
    }
}
