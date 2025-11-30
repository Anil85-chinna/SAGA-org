package com.payment.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import movie_booking_common.common.events.BookingPaymentEvent;
import static movie_booking_common.common.KafkaConfigurationProperties.PAYMENT_EVENTS_TOPIC;

@Component
@Slf4j
public class PaymentEventsProducer {
	private static final Logger log = LoggerFactory.getLogger(PaymentEventsProducer.class);

	private KafkaTemplate<String, Object> template;

	public PaymentEventsProducer(KafkaTemplate<String, Object> template) {
		this.template = template;
	}

	public void publishPaymentSuccessEvent(BookingPaymentEvent event) {
		log.info("Publishing payment success event ...");
		BookingPaymentEvent paymentEvent = new BookingPaymentEvent(event.bookingId(), event.showId(), event.seatIds(),
				true, event.amount());
		template.send(PAYMENT_EVENTS_TOPIC, event.bookingId(), paymentEvent);

	}

	public void publishPaymentFailureEvent(BookingPaymentEvent event) {
		log.info("Publishing payment failure event ...");
		BookingPaymentEvent paymentEvent = new BookingPaymentEvent(event.bookingId(), event.showId(), event.seatIds(),
				false, event.amount());
		template.send(PAYMENT_EVENTS_TOPIC, event.bookingId(), paymentEvent);

	}
}