package com.seat.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import movie_booking_common.common.events.SeatReservedEvent;

import static movie_booking_common.common.KafkaConfigurationProperties.SEAT_RESERVED_TOPIC;

@Component
@Slf4j
public class SeatBookingProducer {

	private static final Logger log = LoggerFactory.getLogger(SeatBookingProducer.class);

	private KafkaTemplate<String, SeatReservedEvent> template;

	public SeatBookingProducer(KafkaTemplate<String, SeatReservedEvent> template) {
		super();
		this.template = template;
	}

	public void publishSeatReserveEvents(SeatReservedEvent reservedEvent) {
		try {
			log.info("SeatReserveProducer:: Publishing seatReserved event for bookingId {}", reservedEvent.bookingId());
			template.send(SEAT_RESERVED_TOPIC, reservedEvent.bookingId(), reservedEvent);
		} catch (Exception e) {
			log.error("SeatReserveProducer:: Error while publishing seatReserved event for bookingId {}: {}",
					reservedEvent.bookingId(), e.getMessage());
		}

	}

}
