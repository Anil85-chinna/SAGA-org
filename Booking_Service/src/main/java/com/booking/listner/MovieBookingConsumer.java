package com.booking.listner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.booking.service.BookingService;

import lombok.extern.slf4j.Slf4j;
import movie_booking_common.common.events.BookingCreatedEvent;

@Component
@Slf4j
public class MovieBookingConsumer {
	private static final Logger log = LoggerFactory.getLogger(MovieBookingConsumer.class);

	private BookingService bookingService;

	public MovieBookingConsumer(BookingService bookingService) {
		super();
		this.bookingService = bookingService;
	}

	@KafkaListener(topics = "MOVIE_BOOKING_EVENTS_TOPIC", groupId = "MOVIE_BOOKING_GROUP")
	public void processingBookingEvent(BookingCreatedEvent bookingEvent) {
		try {
			log.info("BookingListener:: Consuming booking event for id : {}", bookingEvent.bookingId());
			bookingService.bookSeats(bookingEvent);
		} catch (Exception e) {
			log.error("BookingListener:: Error while processing booking event for id : {}", bookingEvent.bookingId(),
					e);
		}
	}

}
