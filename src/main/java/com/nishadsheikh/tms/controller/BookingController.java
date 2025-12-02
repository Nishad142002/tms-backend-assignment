package com.nishadsheikh.tms.controller;

import com.nishadsheikh.tms.entity.Booking;
import com.nishadsheikh.tms.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/booking")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    // 1. POST /booking
    @PostMapping
    public ResponseEntity<Booking> acceptBid(@RequestParam UUID bidId) {
        return new ResponseEntity<>(bookingService.acceptBid(bidId), HttpStatus.CREATED);
    }

    // 2. GET /booking/{bookingId}
    @GetMapping("/{bookingId}")
    public ResponseEntity<Booking> getBooking(@PathVariable UUID bookingId) {
        return ResponseEntity.ok(bookingService.getBookingById(bookingId));
    }

    // 3. PATCH /booking/{bookingId}/cancel
    @PatchMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(@PathVariable UUID bookingId) {
        bookingService.cancelBooking(bookingId);
        return ResponseEntity.noContent().build();
    }
}
