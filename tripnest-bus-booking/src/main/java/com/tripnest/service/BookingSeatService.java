package com.tripnest.service;

import com.tripnest.entity.BookingSeat;
import com.tripnest.repository.BookingSeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingSeatService {

    private static final int LOCK_MINUTES = 5;

    private final BookingSeatRepository bookingSeatRepository;

    public BookingSeatService(
            BookingSeatRepository bookingSeatRepository
    ) {
        this.bookingSeatRepository =
                bookingSeatRepository;
    }

    @Transactional
    public List<BookingSeat> getExpiredLocks() {

        return bookingSeatRepository.findExpiredLocks(
                LocalDateTime.now()
        );
    }

    @Transactional
    public void releaseExpiredLocks() {

        List<BookingSeat> expired =
                bookingSeatRepository.findExpiredLocks(
                        LocalDateTime.now()
                );

        for (BookingSeat bookingSeat : expired) {

            bookingSeat.setStatus(
                    com.tripnest.enums.SeatStatus.AVAILABLE
            );

            bookingSeat.setLockedUntil(null);

            bookingSeatRepository.save(
                    bookingSeat
            );
        }
    }
}