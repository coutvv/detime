package com.lomovtsev.detime.app;

import com.lomovtsev.detime.DecimalTime;
import com.lomovtsev.detime.temporal.DecimalChronoUnit;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Countdown timer ticking in decimal seconds.
 */
public class DeTimer implements Runnable {

    private long remainingNanos;

    private final Consumer<DecimalTime> consumer;

    private volatile boolean running = true;

    /**
     * @param hour decimal hours, 0..9
     * @param min decimal minutes, 0..99
     * @param sec decimal seconds, 0..99
     * @param consumer receives the remaining time on every tick
     */
    public DeTimer(int hour, int min, int sec, Consumer<DecimalTime> consumer) {
        this.consumer = Objects.requireNonNull(consumer, "consumer");
        this.remainingNanos = DecimalTime.of(hour, min, sec).getNanoOfDay();
        consumer.accept(current());
    }

    @Override
    public void run() {
        long tickNanos = DecimalChronoUnit.SECOND.getDuration().toNanos();
        long tickMillis = DecimalChronoUnit.SECOND.getDuration().toMillis();
        while (running && remainingNanos > 0) {
            try {
                TimeUnit.MILLISECONDS.sleep(tickMillis);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
            if (!running) {
                return;
            }
            remainingNanos = Math.max(0, remainingNanos - tickNanos);
            consumer.accept(current());
        }
    }

    public void stop() {
        running = false;
    }

    private DecimalTime current() {
        return DecimalTime.ofNanoOfDay(remainingNanos);
    }

    public static void main(String[] args) throws InterruptedException {
        DeTimer timer = new DeTimer(0, 0, 3, System.out::println);
        Executor executor = Executors.newSingleThreadExecutor();
        executor.execute(timer);
        Thread.sleep(4_000);
        timer.stop();
    }
}
