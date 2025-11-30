package com.seat.repo;




import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.seat.entity.SeatBooking;

public interface SeatInventoryRepository extends JpaRepository<SeatBooking, Long> {

    List<SeatBooking> findByShowIdAndSeatNumberIn(String showId, List<String> seatNumbers);

    List<SeatBooking> findByCurrentBookingId(String bookingId);
}