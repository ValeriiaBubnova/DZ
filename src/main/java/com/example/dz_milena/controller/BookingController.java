package com.example.dz_milena.controller;

import com.example.dz_milena.enums.Status;
import com.example.dz_milena.model.Booking;
import com.example.dz_milena.repository.BookingRepository;
import com.example.dz_milena.service.BookingService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import java.time.LocalDateTime;

import static com.example.dz_milena.constant.Api.BASE_URL;
import static com.example.dz_milena.constant.Api.PAY_URL;

@RestController
@RequestMapping(BASE_URL)
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;

    public BookingController(BookingService bookingService, BookingRepository bookingRepository) {
        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
    }

    @PostMapping
    public Booking create(@RequestParam String email) {
        Booking b = Booking.builder()
                .status(Status.RESERVED)
                .paid(false)
                .email(email)
                .reservedAt(LocalDateTime.now())
                .build();
        return bookingRepository.save(b);
    }

    @PostMapping(PAY_URL)
    public void pay(@PathVariable Long id) {
        bookingService.savePaid(id);
    }
}
