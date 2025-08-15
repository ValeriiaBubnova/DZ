package com.example.dz_milena;

import com.example.dz_milena.enums.Status;
import com.example.dz_milena.model.Booking;
import com.example.dz_milena.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@TestPropertySource(properties = {
        "booking.scheduler.fixed-delay-ms=1000"
})
class SchedulerTest {

    @Autowired
    BookingRepository bookingRepository;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();

        LocalDateTime now = LocalDateTime.now();

        bookingRepository.save(Booking.builder()
                .status(Status.RESERVED)
                .paid(false)
                .reservedAt(now.minusMinutes(10))
                .build());

        bookingRepository.save(Booking.builder()
                .status(Status.RESERVED)
                .paid(false)
                .reservedAt(now.minusSeconds(30))
                .build());

        bookingRepository.save(Booking.builder()
                .status(Status.RESERVED)
                .paid(true)
                .reservedAt(now.minusMinutes(30))
                .build());
    }

    @Test
    void scheduler_should_cancel_old_unpaid() {
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            long cancelled = bookingRepository.findAll().stream()
                    .filter(b -> b.getStatus() == Status.CANCELLED)
                    .count();
            assertThat(cancelled).isEqualTo(1);
        });
    }
}