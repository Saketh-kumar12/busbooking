package com.tripnest.entity;

import com.tripnest.enums.SeatPosition;
import com.tripnest.enums.SeatType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(
        name = "seats",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_seats_bus_seat_number",
                        columnNames = {
                                "bus_id",
                                "seat_number"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_seats_bus",
                        columnList = "bus_id"
                ),
                @Index(
                        name = "idx_seats_bus_type",
                        columnList = "bus_id, seat_type"
                )
        }
)
public class Seat extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "bus_id",
            nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(
                    name = "fk_seats_bus"
            )
    )
    private Bus bus;

    @Column(name = "seat_number", nullable = false, length = 20)
    private String seatNumber;

    @Column(name = "seat_row", nullable = false)
    private Integer rowNumber;

    @Column(name = "seat_column", nullable = false)
    private Integer columnNumber;

    @Enumerated(jakarta.persistence.EnumType.STRING)
    @Column(name = "seat_type", nullable = false, length = 20)
    private SeatType seatType;

    @Enumerated(jakarta.persistence.EnumType.STRING)
    @Column(name = "position", nullable = false, length = 20)
    private SeatPosition position;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @OneToMany(
            mappedBy = "seat",
            fetch = FetchType.LAZY
    )
    private List<BookingSeat> bookingSeats = new ArrayList<>();

	public Bus getBus() {
		return bus;
	}

	public void setBus(Bus bus) {
		this.bus = bus;
	}

	public String getSeatNumber() {
		return seatNumber;
	}

	public void setSeatNumber(String seatNumber) {
		this.seatNumber = seatNumber;
	}

	public Integer getRowNumber() {
		return rowNumber;
	}

	public void setRowNumber(Integer rowNumber) {
		this.rowNumber = rowNumber;
	}

	public Integer getColumnNumber() {
		return columnNumber;
	}

	public void setColumnNumber(Integer columnNumber) {
		this.columnNumber = columnNumber;
	}

	public SeatType getSeatType() {
		return seatType;
	}

	public void setSeatType(SeatType seatType) {
		this.seatType = seatType;
	}

	public SeatPosition getPosition() {
		return position;
	}

	public void setPosition(SeatPosition position) {
		this.position = position;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public List<BookingSeat> getBookingSeats() {
		return bookingSeats;
	}

	public void setBookingSeats(List<BookingSeat> bookingSeats) {
		this.bookingSeats = bookingSeats;
	}

	public Seat(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version, Bus bus, String seatNumber,
			Integer rowNumber, Integer columnNumber, SeatType seatType, SeatPosition position, boolean active,
			List<BookingSeat> bookingSeats) {
		super(id, createdAt, updatedAt, version);
		this.bus = bus;
		this.seatNumber = seatNumber;
		this.rowNumber = rowNumber;
		this.columnNumber = columnNumber;
		this.seatType = seatType;
		this.position = position;
		this.active = active;
		this.bookingSeats = bookingSeats;
	}

	public Seat() {
		super();
	}

	public Seat(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version) {
		super(id, createdAt, updatedAt, version);
	}

    


}