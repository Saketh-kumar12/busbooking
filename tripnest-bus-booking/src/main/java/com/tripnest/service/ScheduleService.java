package com.tripnest.service;

import com.tripnest.entity.Bus;
import com.tripnest.entity.Route;
import com.tripnest.entity.Schedule;
import com.tripnest.enums.ScheduleStatus;
import com.tripnest.repository.ScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final BusService busService;
    private final RouteService routeService;

    public ScheduleService(
            ScheduleRepository scheduleRepository,
            BusService busService,
            RouteService routeService
    ) {
        this.scheduleRepository = scheduleRepository;
        this.busService = busService;
        this.routeService = routeService;
    }

    @Transactional
    public Schedule createSchedule(
            Long busId,
            Long routeId,
            LocalDate departureDate,
            LocalTime departureTime,
            LocalTime arrivalTime,
            java.math.BigDecimal fare
    ) {

        if (departureDate == null) {
            throw new IllegalArgumentException("Departure date is required.");
        }
        if (departureTime == null || arrivalTime == null) {
            throw new IllegalArgumentException("Departure and arrival times are required.");
        }
        if (busId == null || routeId == null) {
            throw new IllegalArgumentException("Bus and route are required.");
        }

        if (!departureDate.isAfter(
                LocalDate.now().minusDays(1)
        )) {

            throw new IllegalArgumentException(
                    "Departure date must be today or later."
            );
        }

        if (!arrivalTime.isAfter(departureTime)) {

            throw new IllegalArgumentException(
                    "Arrival time must be after departure time."
            );
        }

        if (fare == null || fare.signum() <= 0) throw new IllegalArgumentException("Fare must be greater than zero.");
        Bus bus = busService.getById(busId);
        Route route = routeService.getById(routeId);
        var conflicts = scheduleRepository.findPotentialConflictingSchedules(busId, departureDate, departureTime, arrivalTime, java.util.List.of(ScheduleStatus.CANCELLED, ScheduleStatus.COMPLETED));
        if (!conflicts.isEmpty()) throw new IllegalArgumentException("The selected bus already has a conflicting schedule.");

        if (!busService.isActive(bus)) {
            throw new IllegalArgumentException(
                    "Bus is not active."
            );
        }

        if (!route.isActive()) {
            throw new IllegalArgumentException(
                    "Route is not active."
            );
        }

        Schedule schedule = new Schedule();

        schedule.setBus(bus);
        schedule.setRoute(route);

        schedule.setDepartureDate(departureDate);
        schedule.setDepartureTime(departureTime);
        schedule.setArrivalTime(arrivalTime);
        schedule.setArrivalDate(departureDate);
        schedule.setFare(fare);
        schedule.setAvailableSeats(bus.getTotalSeats());

        schedule.setStatus(ScheduleStatus.SCHEDULED);

        return scheduleRepository.save(schedule);
    }

    @Transactional
    public Schedule createSchedule(
            Long busId,
            Long routeId,
            LocalDate departureDate,
            LocalTime departureTime,
            LocalTime arrivalTime
    ) {
        return createSchedule(busId, routeId, departureDate, departureTime,
                arrivalTime, java.math.BigDecimal.valueOf(899));
    }

    @Transactional
    public Schedule updateStatus(Long id, ScheduleStatus status) { Schedule s=getById(id); s.setStatus(status); return scheduleRepository.save(s); }

    @Transactional
    public Schedule updateFare(Long id, java.math.BigDecimal fare) { if(fare==null||fare.signum()<=0) throw new IllegalArgumentException("Fare must be greater than zero."); Schedule s=getById(id); s.setFare(fare); return scheduleRepository.save(s); }

    @Transactional(readOnly = true)
    public Schedule getById(Long id) {

    	return scheduleRepository.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Schedule not found."
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<Schedule> searchSchedules(
            Long sourceCityId,
            Long destinationCityId,
            LocalDate date
    ) {

        if (sourceCityId == null || destinationCityId == null) {
            throw new IllegalArgumentException("Source and destination cities are required.");
        }
        if (sourceCityId.equals(destinationCityId)) {
            throw new IllegalArgumentException("Source and destination cannot be the same.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Travel date is required.");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Travel date cannot be in the past.");
        }

        return scheduleRepository.searchSchedules(
                sourceCityId,
                destinationCityId,
                date,
                ScheduleStatus.SCHEDULED
        );
    }
}