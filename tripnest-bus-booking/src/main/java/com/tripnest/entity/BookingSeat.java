package com.tripnest.entity;

import com.tripnest.enums.SeatStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(
        name = "booking_seats",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_booking_seats_schedule_seat",
                        columnNames = {
                                "schedule_id",
                                "seat_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_booking_seats_booking",
                        columnList = "booking_id"
                ),
                @Index(
                        name = "idx_booking_seats_schedule",
                        columnList = "schedule_id"
                ),
                @Index(
                        name = "idx_booking_seats_status",
                        columnList = "status"
                ),
                @Index(
                        name = "idx_booking_seats_lock",
                        columnList = "locked_until"
                )
        }
)
public class BookingSeat extends BaseEntity {

	
	


	
	
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "booking_id",
            nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(
                    name = "fk_booking_seats_booking"
            )
    )
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "schedule_id",
            nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(
                    name = "fk_booking_seats_schedule"
            )
    )
    private Schedule schedule;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "seat_id",
            nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(
                    name = "fk_booking_seats_seat"
            )
    )
    private Seat seat;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SeatStatus status = SeatStatus.LOCKED;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "fare", nullable = false, precision = 12, scale = 2)
    private BigDecimal fare;

	public Booking getBooking() {
		return booking;
	}

	public void setBooking(Booking booking) {
		this.booking = booking;
	}

	public Schedule getSchedule() {
		return schedule;
	}

	public void setSchedule(Schedule schedule) {
		this.schedule = schedule;
	}

	public Seat getSeat() {
		return seat;
	}

	public void setSeat(Seat seat) {
		this.seat = seat;
	}

	public SeatStatus getStatus() {
		return status;
	}

	public void setStatus(SeatStatus status) {
		this.status = status;
	}

	public LocalDateTime getLockedUntil() {
		return lockedUntil;
	}

	public void setLockedUntil(LocalDateTime lockedUntil) {
		this.lockedUntil = lockedUntil;
	}

	public BigDecimal getFare() {
		return fare;
	}

	public void setFare(BigDecimal fare) {
		this.fare = fare;
	}

	public BookingSeat(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version, Booking booking,
			Schedule schedule, Seat seat, SeatStatus status, LocalDateTime lockedUntil, BigDecimal fare) {
		super(id, createdAt, updatedAt, version);
		this.booking = booking;
		this.schedule = schedule;
		this.seat = seat;
		this.status = status;
		this.lockedUntil = lockedUntil;
		this.fare = fare;
	}

	public BookingSeat() {
		}

    

}