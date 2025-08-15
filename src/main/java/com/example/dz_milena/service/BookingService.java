package com.example.dz_milena.service;

import com.example.dz_milena.annotation.LogExecutionTime;
import com.example.dz_milena.enums.Status;
import com.example.dz_milena.event.BookingPaidEvent;
import com.example.dz_milena.model.Booking;
import com.example.dz_milena.repository.BookingRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final ApplicationEventPublisher events;

    @Transactional
    @LogExecutionTime
    public int cancelMoreThanNeededMinutes(int minutes) {
        return bookingRepository.cancelOlderThanMinutes(minutes);
    }

    @Transactional
    public void savePaid(Long bookingId) {
        Booking b = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        if (b.isPaid()) return;

        b.setPaid(true);
        b.setStatus(Status.PAID);
        bookingRepository.save(b);

        events.publishEvent(new BookingPaidEvent(b.getId(), b.getEmail()));
    }
}