package com.seat.seatBookingService;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.seat.entity.SeatBooking;
import com.seat.messaging.SeatBookingProducer;
import com.seat.repo.SeatInventoryRepository;
import com.seat.utils_mappers.SeatStatus;

import lombok.extern.slf4j.Slf4j;
import movie_booking_common.common.events.SeatReservedEvent;

@Service
@Slf4j
public class SeatBookingService {
	private static final Logger log = LoggerFactory.getLogger(SeatBookingService.class);

	private SeatInventoryRepository seatRepo;

	private SeatBookingProducer seatProducer;

	public SeatBookingService(SeatInventoryRepository seatRepo, SeatBookingProducer seatProducer) {
		super();
		this.seatRepo = seatRepo;
		this.seatProducer = seatProducer;
	}

	public void bookSeats(SeatReservedEvent seatEvent) {
		log.info("SeatInventoryService:: Processing bookingCreated for bookingId {}", seatEvent.bookingId());

		// Fetch seat inventories for the given show and seat numbers
		List<SeatBooking> seats = seatRepo.findByShowIdAndSeatNumberIn(seatEvent.showId(), seatEvent.seatIds());

		// Check if all seats are available
		boolean allAvailable = seats.stream().allMatch(s -> s.getStatus() == SeatStatus.AVAILABLE);

		if (allAvailable) {
			// Update seat status to LOCKED and set current booking ID
			seats.forEach(s -> {
				s.setStatus(SeatStatus.LOCKED);
				s.setCurrentBookingId(seatEvent.bookingId());
			});

			seatRepo.saveAll(seats);

			// Publish seat reserved event
			seatProducer.publishSeatReserveEvents(new SeatReservedEvent(seatEvent.bookingId(), seatEvent.showId(),
					seatEvent.seatIds(), true, seatEvent.amount()));
			log.info("SeatInventoryService:: Seats locked successfully for bookingId {}", seatEvent.bookingId());
		} else {
			log.warn("SeatInventoryService:: Seat locking failed for bookingId {}. Some seats are not available.",
					seatEvent.bookingId());
			// Publish seat reserved event with failure
			seatProducer.publishSeatReserveEvents(new SeatReservedEvent(seatEvent.bookingId(), seatEvent.showId(),
					seatEvent.seatIds(), false, seatEvent.amount()));
		}
	}

	public void rollbackSeatReservationOnFailure(String bookingId) {
		log.info("SeatInventoryService:: Releasing seats for bookingId {}", bookingId);

		List<SeatBooking> bookingSeats = seatRepo.findByCurrentBookingId(bookingId);

		bookingSeats.forEach(s -> {
			s.setStatus(SeatStatus.AVAILABLE);
			s.setCurrentBookingId(null);
		});

		seatRepo.saveAll(bookingSeats);
		log.info("SeatInventoryService:: Seats released successfully for bookingId {}", bookingId);

		// send failed event to downstream (booking-service)

		seatProducer.publishSeatReserveEvents(new SeatReservedEvent(bookingId, null, null, false, 0));
	}

}
