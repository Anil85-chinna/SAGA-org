package com.orgster.service;

import static movie_booking_common.common.KafkaConfigurationProperties.MOVIE_BOOKING_EVENTS_TOPIC;
import static movie_booking_common.common.KafkaConfigurationProperties.SEAT_RESERVED_CMD_TOPIC;
import static movie_booking_common.common.KafkaConfigurationProperties.PAYMENT_EVENTS_TOPIC;
import static movie_booking_common.common.KafkaConfigurationProperties.ORCHESTRATOR_CONSUMER_GROUP;
import static movie_booking_common.common.KafkaConfigurationProperties.SEAT_RESERVED_TOPIC;
import static movie_booking_common.common.KafkaConfigurationProperties.PAYMENT_EVENTS_CMD_TOPIC;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import movie_booking_common.common.events.BookingCreatedEvent;
import movie_booking_common.common.events.BookingPaymentEvent;
import movie_booking_common.common.events.SeatReservedEvent;
import movie_booking_common.common.request.BookingRequest;

@Service
@Slf4j
public class BookingOrgestraterService {

	private KafkaTemplate<String, Object> template;
	private static final Logger log = LoggerFactory.getLogger(BookingOrgestraterService.class);

	public BookingOrgestraterService(KafkaTemplate<String, Object> template) {
		super();
		this.template = template;
	}

	public String createBooking(BookingRequest bookingRequest) {
		// Now i need to send booking create event to booking service
		String bookingId = generateBookingId();
		BookingCreatedEvent bookingCreatedEvent = buildBookingCreateEvents(bookingRequest, bookingId);
		template.send(MOVIE_BOOKING_EVENTS_TOPIC, bookingId, bookingCreatedEvent);
		log.info("MovieBookingOrchestrator:: Published bookingCreated event for bookingId: {}", bookingId);

		// Now i am sending event for seat booking service
		SeatReservedEvent seatReservedEvent = new SeatReservedEvent(bookingId, bookingRequest.showId(),
				bookingRequest.seatIds(), true, bookingRequest.amount());
		template.send(SEAT_RESERVED_CMD_TOPIC, bookingId, seatReservedEvent);
		log.info("MovieBookingOrchestrator:: Published seatReserve request for bookingId: {}", bookingId);
		return bookingId;
	}

	@KafkaListener(topics = SEAT_RESERVED_TOPIC, groupId = ORCHESTRATOR_CONSUMER_GROUP)
	public void onSeatReserve(SeatReservedEvent event) {
		log.info("MovieBookingOrchestrator:: Consuming seatReserved event for bookingId: {}", event.bookingId());

		if (event.reserved()) {
			sendPaymentRequest(event);
			log.info("Orchestrator published BookingPaymentEvent (request) to {}", "Payment-Service");
		} else {
			sendRollbackToBookingService(event);
			log.info("Orchestrator published BookingCreatedEvent (FAILED) to {}", "Booking-Service");
		}

	}

	@KafkaListener(topics = PAYMENT_EVENTS_TOPIC, groupId = ORCHESTRATOR_CONSUMER_GROUP)
	public void onPaymentStatus(BookingPaymentEvent event) {
		log.info("MovieBookingOrchestrator:: Consuming payment event for bookingId: {}", event.bookingId());
		if (event.paymentCompleted()) {
			// update booking status to confirm
			confirmBookingStatus(event);
			log.info("Orchestrator published BookingCreatedEvent (CONFIRMED)");

		} else {
			// send rollback cmd to seat inventory service
			SeatReservedEvent seatFailureEvent = new SeatReservedEvent(event.bookingId(), event.showId(),
					event.seatIds(), false, event.amount());
			template.send(SEAT_RESERVED_CMD_TOPIC, event.bookingId(), seatFailureEvent);
			log.info("Orchestrator published SeatReservedEvent (release/failed) to {}", "Seat-Service");
		}

	}

	private void confirmBookingStatus(BookingPaymentEvent event) {
		BookingCreatedEvent bookingSuccessEvent = new BookingCreatedEvent(event.bookingId(), null, event.showId(),
				event.seatIds(), event.amount(), "CONFIRMED");
		template.send(MOVIE_BOOKING_EVENTS_TOPIC, event.bookingId(), bookingSuccessEvent);
	}

	private void sendRollbackToBookingService(SeatReservedEvent event) {

		BookingCreatedEvent bookingFailureEvent = new BookingCreatedEvent(event.bookingId(), null, event.showId(),
				event.seatIds(), event.amount(), "FAILED");
		template.send(MOVIE_BOOKING_EVENTS_TOPIC, event.bookingId(), bookingFailureEvent);
	}

	private void sendPaymentRequest(SeatReservedEvent event) {
		BookingPaymentEvent paymentEvent = new BookingPaymentEvent(event.bookingId(), event.showId(), event.seatIds(),
				false, event.amount());
		template.send(PAYMENT_EVENTS_CMD_TOPIC, event.bookingId(), paymentEvent);
	}

	private static BookingCreatedEvent buildBookingCreateEvents(BookingRequest request, String bookingId) {
		return new BookingCreatedEvent(bookingId, request.userId(), request.showId(), request.seatIds(),
				request.amount(), "PENDING");
	}

	private String generateBookingId() {
		return UUID.randomUUID().toString().split("-")[0];
	}
}