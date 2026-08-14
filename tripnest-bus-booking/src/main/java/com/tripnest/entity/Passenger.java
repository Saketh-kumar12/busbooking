package com.tripnest.entity;

import java.time.LocalDateTime;

import com.tripnest.enums.Gender;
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



@Entity
@Table(
        name = "passengers",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_passengers_booking_seat",
                        columnNames = "booking_seat_id"
                )
        },
        indexes = {
                @Index(
                        name = "idx_passengers_booking",
                        columnList = "booking_id"
                ),
                @Index(
                        name = "idx_passengers_name",
                        columnList = "full_name"
                )
        }
)
public class Passenger extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "booking_id",
            nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(
                    name = "fk_passengers_booking"
            )
    )
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "booking_seat_id",
            nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(
                    name = "fk_passengers_booking_seat"
            )
    )
    private BookingSeat bookingSeat;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "age", nullable = false)
    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 20)
    private Gender gender;

    @Column(name = "mobile_number", nullable = false, length = 20)
    private String mobileNumber;

    @Column(name = "email", length = 100)
    private String email;

	public Booking getBooking() {
		return booking;
	}

	public void setBooking(Booking booking) {
		this.booking = booking;
	}

	public BookingSeat getBookingSeat() {
		return bookingSeat;
	}

	public void setBookingSeat(BookingSeat bookingSeat) {
		this.bookingSeat = bookingSeat;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public Integer getAge() {
		return age;
	}

	public void setAge(Integer age) {
		this.age = age;
	}

	public Gender getGender() {
		return gender;
	}

	public void setGender(Gender gender) {
		this.gender = gender;
	}

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Passenger(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version, Booking booking,
			BookingSeat bookingSeat, String fullName, Integer age, Gender gender, String mobileNumber, String email) {
		super(id, createdAt, updatedAt, version);
		this.booking = booking;
		this.bookingSeat = bookingSeat;
		this.fullName = fullName;
		this.age = age;
		this.gender = gender;
		this.mobileNumber = mobileNumber;
		this.email = email;
	}

	public Passenger(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version) {
		super(id, createdAt, updatedAt, version);
	}

    public Passenger() {
    }

}