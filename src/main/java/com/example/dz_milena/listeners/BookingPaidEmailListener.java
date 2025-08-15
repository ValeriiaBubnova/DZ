package com.example.dz_milena.listeners;

import com.example.dz_milena.event.BookingPaidEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component

public class BookingPaidEmailListener {
    private final JavaMailSender mailSender;

    public BookingPaidEmailListener(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBookingPaid(BookingPaidEvent event) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(event.email());
        msg.setSubject("Оплата бронирования #" + event.bookingId());
        msg.setText("Спасибо! Ваше бронирование №" + event.bookingId() + " успешно оплачено.");
        mailSender.send(msg);

        System.out.println("[email] sent to " + event.email() + " for booking " + event.bookingId());
    }
}

