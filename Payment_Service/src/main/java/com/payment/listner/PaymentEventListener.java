package com.payment.listner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.payment.service.PaymentService;

import com.payment.service.PaymentService;

import lombok.extern.slf4j.Slf4j;
import movie_booking_common.common.events.BookingPaymentEvent;

@Slf4j
@Service
public class PaymentEventListener {

	private static final Logger log = LoggerFactory.getLogger(PaymentEventListener.class);

	private final PaymentService paymentService;

	public PaymentEventListener(PaymentService paymentService) {
		super();
		this.paymentService = paymentService;
	}

	@KafkaListener(topics = "PAYMENT_EVENTS_CMD_TOPIC", groupId = "PAYMENT_EVENT_GROUP")
	public void consumePaymentEvent(BookingPaymentEvent bookingEvent) {
		try {
			log.info("PaymentEventListener:: Processing payment events");
			paymentService.processPayment(bookingEvent);
		} catch (Exception e) {
			log.error("Error processing payment event for bookingId {}: {}", bookingEvent.bookingId(), e.getMessage());
		}

	}

}
