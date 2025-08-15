package com.example.dz_milena.scheduler;

import com.example.dz_milena.service.BookingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class Scheduler {
    private final BookingService bookingService;

    public Scheduler(BookingService bookingService) {
        this.bookingService = bookingService;
    }
    @Value("${booking.scheduler.timeout-minutes:15}")
    private int timeoutMinutes;

    @Scheduled(fixedDelayString = "${booking.scheduler.fixed-delay-ms:50000}")
    public void scheduleFixedDelay() {
        int minutes = timeoutMinutes;
        int updated = bookingService.cancelMoreThanNeededMinutes(minutes);
        System.out.println("[scheduler] tick, updated=" + updated);
        }
    }




