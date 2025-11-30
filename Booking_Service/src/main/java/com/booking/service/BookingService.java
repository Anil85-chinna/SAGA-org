package com.booking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.booking.entity.Booking;
import com.booking.repo.BookingRepository;
import com.booking.utils_mappers.BookingRequestToEntityMapper;

import lombok.extern.slf4j.Slf4j;
import movie_booking_common.common.events.BookingCreatedEvent;

@Service
@Slf4j
public class BookingService {

	private static final Logger log = LoggerFactory.getLogger(BookingService.class);

	private BookingRepository bookingRepo;

	public BookingService(BookingRepository bookingRepo) {
		super();
		this.bookingRepo = bookingRepo;
	}

	public void bookSeats(BookingCreatedEvent bookingEvent) {
		log.info("BookingService:: Processing booking for user {} for show {}", bookingEvent.userId(),
				bookingEvent.showId());
		Booking booking = null;
		Booking exsitingBooking = bookingRepo.findByBookingCode(bookingEvent.bookingId());
		// checking exsting booking id there r not
		if (exsitingBooking == null) {
			// now i need to create new booking
			log.info("BookingService:: Creating new booking for id {}", bookingEvent.bookingId());
			booking = BookingRequestToEntityMapper.mapEvents(bookingEvent);
		} else {
			// UPDATE
			booking = updateExistingBooking(exsitingBooking, bookingEvent);
			log.info("BookingService:: Updating existing booking for id {}", bookingEvent.bookingId());
		}

		// Save the new or updated booking
		var saved = bookingRepo.save(booking);

		log.info("BookingService:: Booking saved: reservation id {} | status {}", saved.getBookingCode(),
				saved.getStatus());
	}

	private Booking updateExistingBooking(Booking existing, BookingCreatedEvent event) {
		// Only update what makes sense for CONFIRMED / FAILED flows
		existing.setStatus(event.status());
		return existing;
	}

}
