package com.tripnest.service;

import com.tripnest.entity.Bus;
import com.tripnest.entity.Seat;
import com.tripnest.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SeatService {

    private final SeatRepository seatRepository;
    private final BusService busService;

    public SeatService(
            SeatRepository seatRepository,
            BusService busService
    ) {
        this.seatRepository = seatRepository;
        this.busService = busService;
    }

    @Transactional
    public Seat createSeat(
            Long busId,
            Seat seat
    ) {

        Bus bus = busService.getById(busId);

        if (seatRepository.existsByBusIdAndSeatNumber(
                busId,
                seat.getSeatNumber()
        )) {

            throw new IllegalArgumentException(
                    "Seat number already exists."
            );
        }

        seat.setBus(bus);
        seat.setActive(true);

        return seatRepository.save(seat);
    }

    @Transactional(readOnly = true)
    public List<Seat> getBusSeats(Long busId) {

        busService.getById(busId);

        return seatRepository
                .findByBusIdAndActiveTrueOrderByRowNumberAscColumnNumberAsc(
                        busId
                );
    }

    @Transactional(readOnly = true)
    public List<Seat> getAvailableSeats(
            Long busId,
            Long scheduleId
    ) {

        return seatRepository.findAvailableSeats(
                busId,
                scheduleId
        );
    }
}