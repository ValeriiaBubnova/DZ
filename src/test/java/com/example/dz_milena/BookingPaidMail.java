package com.example.dz_milena;

import com.example.dz_milena.enums.Status;
import com.example.dz_milena.model.Booking;
import com.example.dz_milena.repository.BookingRepository;
import com.example.dz_milena.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@SpringBootTest
public class BookingPaidMail {

    @Autowired
    BookingRepository bookingRepository;
    @Autowired
    BookingService bookingService;

    @MockitoBean
    JavaMailSender mailSender;

    @Test
    void sendsEmailAfterPaid() {
        Booking b = bookingRepository.save(
                Booking.builder()
                        .status(Status.RESERVED)
                        .paid(false)
                        .email("test@example.com")
                        .reservedAt(LocalDateTime.now())
                        .build()
        );

        bookingService.savePaid(b.getId());
        verify(mailSender, timeout(1500)).send(any(SimpleMailMessage.class));

        Booking reloaded = bookingRepository.findById(b.getId()).orElseThrow();
        assertThat(reloaded.isPaid()).isTrue();
        assertThat(reloaded.getStatus()).isEqualTo(Status.PAID);
    }

    @Test
    void idempotent_NoSecondEmailWhenAlreadyPaid() {
        Booking b = bookingRepository.save(
                Booking.builder()
                        .status(Status.RESERVED)
                        .paid(false)
                        .email("idempotent@example.com")
                        .reservedAt(LocalDateTime.now())
                        .build()
        );

        bookingService.savePaid(b.getId());
        verify(mailSender, timeout(1500).times(1)).send(any(SimpleMailMessage.class));

        bookingService.savePaid(b.getId());
        verify(mailSender, timeout(500).times(1)).send(any(SimpleMailMessage.class));
    }
}
