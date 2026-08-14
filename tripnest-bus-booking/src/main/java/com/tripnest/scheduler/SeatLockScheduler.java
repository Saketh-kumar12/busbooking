package com.tripnest.scheduler;

import com.tripnest.entity.BookingSeat;
import com.tripnest.enums.BookingStatus;
import com.tripnest.enums.SeatStatus;
import com.tripnest.repository.BookingRepository;
import com.tripnest.repository.BookingSeatRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SeatLockScheduler {

    private final BookingSeatRepository bookingSeatRepository;
    private final BookingRepository bookingRepository;

    public SeatLockScheduler(
            BookingSeatRepository bookingSeatRepository,
            BookingRepository bookingRepository
    ) {
        this.bookingSeatRepository =
                bookingSeatRepository;

        this.bookingRepository =
                bookingRepository;
    }

    @Scheduled(fixedRate = 30000)
    @Transactional
    public void releaseExpiredLocks() {

        LocalDateTime now =
                LocalDateTime.now();

        List<BookingSeat> expired =
                bookingSeatRepository
                        .findExpiredLocks(now);

        for (BookingSeat bookingSeat :
                expired) {

            bookingSeat.setStatus(
                    SeatStatus.AVAILABLE
            );

            bookingSeat.setLockedUntil(null);

            bookingSeatRepository.save(
                    bookingSeat
            );

            BookingSeat bs = bookingSeat;

            if (bs.getBooking() != null) {

                var booking =
                        bs.getBooking();

                boolean allReleased =
                        bookingSeatRepository
                                .areAllSeatsReleased(
                                        booking.getId()
                                );

                if (allReleased &&
                        booking.getStatus()
                                == BookingStatus.PENDING) {

                    booking.setStatus(
                            BookingStatus.EXPIRED
                    );

                    bookingRepository.save(
                            booking
                    );
                }
            }
        }
    }
}