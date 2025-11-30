package com.seat.entity.listner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.seat.seatBookingService.SeatBookingService;

import lombok.extern.slf4j.Slf4j;
import movie_booking_common.common.events.SeatReservedEvent;

@Component
@Slf4j
public class SeatBookingConsumer {

	private static final Logger log = LoggerFactory.getLogger(SeatBookingConsumer.class);

	private SeatBookingService seatBookingService;

	public SeatBookingConsumer(SeatBookingService seatBookingService) {
		super();
		this.seatBookingService = seatBookingService;
	}

	@KafkaListener(topics = "SEAT_RESERVED_CMD_TOPIC", groupId = "SEAT_EVENT_GROUP")
	public void seatBookingEvent(SeatReservedEvent seatEvent) {
		log.info("SeatReserveEventListener:: Consuming seat reserve event");

		if (seatEvent.reserved()) {
			// now we are booking seats now
			seatBookingService.bookSeats(seatEvent);
			log.info("SeatReserveEventListener:: Seats reserved successfully for bookingId {}", seatEvent.bookingId());
		} else {
			// rollback for if any middle payment is failed r any other possibilities
			seatBookingService.rollbackSeatReservationOnFailure(seatEvent.bookingId());
			log.warn(
					"SeatReserveEventListener:: Seat reservation failed for bookingId {}. Rolling back any locked seats.",
					seatEvent.bookingId());

		}

	}

}
