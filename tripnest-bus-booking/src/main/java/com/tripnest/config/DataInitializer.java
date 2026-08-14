package com.tripnest.config;

import com.tripnest.entity.Role;
import com.tripnest.entity.User;
import com.tripnest.enums.RoleName;
import com.tripnest.repository.RoleRepository;
import com.tripnest.repository.UserRepository;
import com.tripnest.repository.CityRepository;
import com.tripnest.repository.RouteRepository;
import com.tripnest.repository.BusRepository;
import com.tripnest.repository.SeatRepository;
import com.tripnest.repository.ScheduleRepository;
import com.tripnest.repository.OfferRepository;
import com.tripnest.entity.City;
import com.tripnest.entity.Route;
import com.tripnest.entity.Bus;
import com.tripnest.entity.Seat;
import com.tripnest.entity.Schedule;
import com.tripnest.entity.Offer;
import com.tripnest.enums.BusType;
import com.tripnest.enums.SeatType;
import com.tripnest.enums.SeatPosition;
import com.tripnest.enums.ScheduleStatus;
import com.tripnest.enums.DiscountType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeData(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            CityRepository cityRepository,
            RouteRepository routeRepository,
            BusRepository busRepository,
            SeatRepository seatRepository,
            ScheduleRepository scheduleRepository,
            OfferRepository offerRepository
    ) {

        return args -> {

            // ==========================================
            // 1. CREATE ROLE_USER IF NOT EXISTS
            // ==========================================

            Role userRole = roleRepository
                    .findByName(RoleName.ROLE_USER)
                    .orElseGet(() -> {

                        Role role = new Role();

                        role.setName(RoleName.ROLE_USER);

                        return roleRepository.save(role);
                    });


            // ==========================================
            // 2. CREATE ROLE_ADMIN IF NOT EXISTS
            // ==========================================

            Role adminRole = roleRepository
                    .findByName(RoleName.ROLE_ADMIN)
                    .orElseGet(() -> {

                        Role role = new Role();

                        role.setName(RoleName.ROLE_ADMIN);

                        return roleRepository.save(role);
                    });


            // ==========================================
            // 3. CREATE DEFAULT ADMIN IF NOT EXISTS
            // ==========================================

            String adminEmail = "admin@tripnest.com";

            if (!userRepository
                    .findByEmailIgnoreCase(adminEmail)
                    .isPresent()) {

                User admin = new User();

                admin.setFirstName("TripNest");
                admin.setLastName("Admin");

                admin.setEmail(adminEmail);
                admin.setPhone("9999999999");

                admin.setPassword(
                        passwordEncoder.encode("Admin@123")
                );

                admin.setEnabled(true);

                admin.getRoles().add(adminRole);

                userRepository.save(admin);

                System.out.println(
                        "=========================================="
                );

                System.out.println(
                        "TripNest Admin Created"
                );

                System.out.println(
                        "Email    : admin@tripnest.com"
                );

                System.out.println(
                        "Password : Admin@123"
                );

                System.out.println(
                        "=========================================="
                );
            }

            else {

                System.out.println(
                        "TripNest Admin already exists."
                );
            }

            seedDemoData(cityRepository, routeRepository, busRepository,
                    seatRepository, scheduleRepository, offerRepository);
        };
    }

    private void seedDemoData(CityRepository cityRepository,
                              RouteRepository routeRepository,
                              BusRepository busRepository,
                              SeatRepository seatRepository,
                              ScheduleRepository scheduleRepository,
                              OfferRepository offerRepository) {

        City hyderabad = cityRepository.findByNameIgnoreCaseAndStateIgnoreCase("Hyderabad", "Telangana")
                .orElseGet(() -> cityRepository.save(city("Hyderabad", "Telangana")));
        City bengaluru = cityRepository.findByNameIgnoreCaseAndStateIgnoreCase("Bengaluru", "Karnataka")
                .orElseGet(() -> cityRepository.save(city("Bengaluru", "Karnataka")));
        City chennai = cityRepository.findByNameIgnoreCaseAndStateIgnoreCase("Chennai", "Tamil Nadu")
                .orElseGet(() -> cityRepository.save(city("Chennai", "Tamil Nadu")));

        Route route = routeRepository.findActiveRoute(hyderabad.getId(), bengaluru.getId())
                .orElseGet(() -> {
                    Route r = new Route();
                    r.setSourceCity(hyderabad);
                    r.setDestinationCity(bengaluru);
                    r.setDistance(BigDecimal.valueOf(570));
                    r.setEstimatedDuration("10h 30m");
                    r.setActive(true);
                    return routeRepository.save(r);
                });

        Bus bus = busRepository.findByBusNumberIgnoreCase("TS09TRIP001")
                .orElseGet(() -> {
                    Bus b = new Bus();
                    b.setBusNumber("TS09TRIP001");
                    b.setBusName("TripNest Express");
                    b.setOperatorName("TripNest Travels");
                    b.setBusType(BusType.AC_SEATER);
                    b.setTotalSeats(40);
                    b.setStatus(com.tripnest.enums.BusStatus.ACTIVE);
                    return busRepository.save(b);
                });

        if (seatRepository.countByBusIdAndActiveTrue(bus.getId()) == 0) {
            for (int i = 1; i <= 40; i++) {
                Seat s = new Seat();
                s.setBus(bus);
                s.setSeatNumber("S" + i);
                s.setRowNumber((i - 1) / 4 + 1);
                s.setColumnNumber((i - 1) % 4 + 1);
                s.setSeatType(SeatType.SEATER);
                s.setPosition((i % 4 == 1 || i % 4 == 0) ? SeatPosition.WINDOW : SeatPosition.AISLE);
                s.setActive(true);
                seatRepository.save(s);
            }
        }

        for (int offset = 1; offset <= 7; offset++) {
            LocalDate date = LocalDate.now().plusDays(offset);
            if (scheduleRepository.findByBusIdAndDepartureDate(bus.getId(), date).isEmpty()) {
                Schedule s = new Schedule();
                s.setBus(bus);
                s.setRoute(route);
                s.setDepartureDate(date);
                s.setDepartureTime(LocalTime.of(21, 0));
                s.setArrivalDate(date.plusDays(1));
                s.setArrivalTime(LocalTime.of(7, 30));
                s.setFare(BigDecimal.valueOf(899));
                s.setAvailableSeats(40);
                s.setStatus(ScheduleStatus.SCHEDULED);
                scheduleRepository.save(s);
            }
        }

        if (offerRepository.findByCodeIgnoreCase("WELCOME100").isEmpty()) {
            Offer offer = new Offer();
            offer.setCode("WELCOME100");
            offer.setTitle("Welcome Offer");
            offer.setDescription("Flat ₹100 off on your first demo booking.");
            offer.setDiscountType(DiscountType.FIXED);
            offer.setDiscountValue(BigDecimal.valueOf(100));
            offer.setMinimumAmount(BigDecimal.valueOf(500));
            offer.setMaximumDiscount(BigDecimal.valueOf(100));
            offer.setValidFrom(LocalDate.now().atStartOfDay());
            offer.setValidTo(LocalDate.now().plusMonths(3).atStartOfDay());
            offer.setUsageLimit(1000);
            offer.setUsageCount(0);
            offer.setActive(true);
            offerRepository.save(offer);
        }
    }

    private City city(String name, String state) {
        City c = new City();
        c.setName(name);
        c.setState(state);
        c.setActive(true);
        return c;
    }
}