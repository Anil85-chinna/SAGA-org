package com.orgster.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.orgster.service.BookingOrgestraterService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import movie_booking_common.common.request.BookingRequest;

@RestController
@RequestMapping("/orchestrator")
public class BookingOrgestraterController {

	private BookingOrgestraterService bookingOrgService;

	public BookingOrgestraterController(BookingOrgestraterService bookingOrgService) {
		super();
		this.bookingOrgService = bookingOrgService;
	}

	@PostMapping("/booking")
	public String startSaga(@RequestBody BookingRequest bookingRequest) {
		return bookingOrgService.createBooking(bookingRequest);
	}

}
