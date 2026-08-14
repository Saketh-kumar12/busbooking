package com.tripnest.service;

import com.tripnest.entity.Booking;
import com.tripnest.entity.Passenger;
import com.tripnest.repository.PassengerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PassengerService {

    private final PassengerRepository passengerRepository;
    private final BookingService bookingService;

    public PassengerService(
            PassengerRepository passengerRepository,
            BookingService bookingService
    ) {
        this.passengerRepository = passengerRepository;
        this.bookingService = bookingService;
    }

    @Transactional
    public Passenger addPassenger(
            Long bookingId,
            Passenger passenger
    ) {

        Booking booking =
                bookingService.getBooking(bookingId);

        passenger.setBooking(booking);

        return passengerRepository.save(passenger);
    }

    @Transactional(readOnly = true)
    public List<Passenger> getBookingPassengers(Long bookingId) {

        bookingService.getBooking(bookingId);

        return passengerRepository
                .findPassengersWithSeats(bookingId);
    }
}