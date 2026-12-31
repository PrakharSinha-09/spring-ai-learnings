package com.example.springai_demo.tool;

import com.example.springai_demo.dto.BookingResponse;
import com.example.springai_demo.dto.BookingsListResponse;
import com.example.springai_demo.entity.BookingStatus;
import com.example.springai_demo.entity.FlightBooking;
import com.example.springai_demo.service.FlightBookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlightBookingTools {

    private final FlightBookingService flightBookingService;

    @Tool(
            name = "create_booking",
            description = "Create a new flight booking and save it. Call this when the user asks to book a flight and has given a destination and departure time."
    )
    public BookingResponse createBooking(@ToolParam(description = "The user ID of the person making the booking.") String userId,
                                         @ToolParam(description = "The destination for the flight.") String destination,
                                         @ToolParam(description = "The departure time for the flight in ISO-8601 format.") Instant departureTime) {
        log.info("TOOL createBooking: userId={}, destination={}, departureTime={}",
                userId, destination, departureTime);
        var flightBooking = flightBookingService.createBooking(userId, destination, departureTime);
        return new BookingResponse(flightBooking.getId(), flightBooking.getDestination(), flightBooking.getDepartureTime(), flightBooking.getBookingStatus());
    }

    @Tool(
            name = "get_user_bookings",
            description = "Retrieve all flight bookings for the current user, sorted by departure time (most recent first). " +
                    "Returns an empty list message if none exist."
    )
    public BookingsListResponse getUserBookings(
            @ToolParam(description = "The unique user ID")
            String userId
    ) {
        List<FlightBooking> bookings = flightBookingService.getUserBookings(userId);

        List<BookingResponse> responses = bookings.stream()
                .map(b -> new BookingResponse(
                        b.getId(),
                        b.getDestination(),
                        b.getDepartureTime(),
                        b.getBookingStatus()
                ))
                .toList();

        String message = bookings.isEmpty()
                ? "You have no upcoming flight bookings."
                : "Here are your current flight bookings:";

        return new BookingsListResponse(responses, message);
    }

    @Tool(
            name = "update_booking_status",
            description = "Update the status of an existing flight booking (e.g., cancel it). " +
                    "Only the owner of the booking can modify it. " +
                    "Common use: set status to CANCELLED."
    )
    public BookingResponse updateBookingStatus(
            @ToolParam(description = "The booking ID returned from create or get bookings", required = true)
            Long bookingId,

            @ToolParam(description = "The user ID who owns the booking", required = true)
            String userId,

            @ToolParam(description = "New status: CONFIRMED, CANCELLED, or PENDING", required = true)
            BookingStatus newStatus
    ) {
        FlightBooking updated = flightBookingService.updateBookingStatus(bookingId, userId, newStatus);
        return new BookingResponse(
                updated.getId(),
                updated.getDestination(),
                updated.getDepartureTime(),
                updated.getBookingStatus()
        );
    }
}