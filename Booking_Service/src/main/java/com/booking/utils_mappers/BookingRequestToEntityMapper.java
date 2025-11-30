package com.booking.utils_mappers;
import java.util.UUID;

import com.booking.entity.Booking;

import movie_booking_common.common.events.BookingCreatedEvent;
import movie_booking_common.common.request.BookingRequest;

public class BookingRequestToEntityMapper {

    public static Booking map(BookingRequest request) {
        var reservationCode = UUID.randomUUID().toString().split("-")[0];
        Booking booking = new Booking();
        booking.setId(System.currentTimeMillis());
        booking.setShowId(request.showId());
        booking.setBookingCode(reservationCode);
        booking.setSeatIds(request.seatIds());
        booking.setUserId(request.userId());
        booking.setStatus("CONFIRMED");
        booking.setCreatedAt(java.time.Instant.now());
        booking.setAmount(request.amount());
        return booking;
    }

    public static Booking mapEvents(BookingCreatedEvent request) {
        Booking booking = new Booking();
        booking.setId(System.currentTimeMillis());
        booking.setShowId(request.showId());
        booking.setBookingCode(request.bookingId());
        booking.setSeatIds(request.seatIds());
        booking.setUserId(request.userId());
        booking.setStatus(request.status());
        booking.setCreatedAt(java.time.Instant.now());
        booking.setAmount(request.amount());
        return booking;
    }
}