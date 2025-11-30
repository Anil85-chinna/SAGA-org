package com.booking.utils_mappers;

import com.booking.entity.Booking;

import movie_booking_common.common.response.BookingResponse;

public class EntityToBookingResponseMapper {

	public static BookingResponse map(Booking booking) {
		return new BookingResponse(booking.getBookingCode(), booking.getStatus());
	}
}