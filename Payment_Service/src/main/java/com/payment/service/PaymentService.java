package com.payment.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.payment.exception.PaymentServiceException;
import com.payment.producer.PaymentEventsProducer;

import lombok.extern.slf4j.Slf4j;
import movie_booking_common.common.events.BookingPaymentEvent;

@Slf4j
@Service
public class PaymentService {

	private final KafkaTemplate<String, Object> kafkaTemplate;

	private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

	@Autowired
	private PaymentEventsProducer eventsProducer;

	public PaymentService(KafkaTemplate<String, Object> kafkaTemplate, PaymentEventsProducer eventsProducer) {
		super();
		this.kafkaTemplate = kafkaTemplate;
		this.eventsProducer = eventsProducer;
	}

	public void processPayment(BookingPaymentEvent bookingEvent) {
		log.info("Processing payment event for bookingId: {}", bookingEvent.bookingId());
		try {
			log.info("Processing payment for bookingId: {}", bookingEvent.bookingId());

			// Simulate payment failure scenario
			if (bookingEvent.amount() > 2000) {
				log.info("Payment amount exceeds limit for bookingId: {}", bookingEvent.bookingId());
				// failure events
				eventsProducer.publishPaymentFailureEvent(bookingEvent);
				// throw new RuntimeException("Payment amount exceeds limit");
			} else {
				// success event
				eventsProducer.publishPaymentSuccessEvent(bookingEvent);
				log.info("✅ Payment successful for bookingId: {}", bookingEvent.bookingId());

			}

		} catch (Exception e) {
			log.error("❌ Payment failed for bookingId: {}. Reason: {}", bookingEvent.bookingId(), e.getMessage());
			throw new PaymentServiceException("Payment processing failed for bookingId: " + bookingEvent.bookingId());
		}

	}

}
