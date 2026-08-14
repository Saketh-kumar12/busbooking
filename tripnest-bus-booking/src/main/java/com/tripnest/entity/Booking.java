package com.tripnest.entity;

import com.tripnest.enums.BookingStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(
        name = "bookings",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_bookings_booking_code",
                        columnNames = "booking_code"
                )
        },
        indexes = {
                @Index(
                        name = "idx_bookings_user",
                        columnList = "user_id"
                ),
                @Index(
                        name = "idx_bookings_schedule",
                        columnList = "schedule_id"
                ),
                @Index(
                        name = "idx_bookings_status",
                        columnList = "status"
                ),
                @Index(
                        name = "idx_bookings_created_at",
                        columnList = "created_at"
                )
        }
)
public class Booking extends BaseEntity {

	
	
	@Column(
	        name = "refund_amount",
	        precision = 12,
	        scale = 2
	)
	private BigDecimal refundAmount;

	@Column(
	        name = "ticket_number",
	        unique = true
	)
	private String ticketNumber;

	@Column(name = "confirmed_at")
	private LocalDateTime confirmedAt;

	
    @Column(name = "booking_code", nullable = false, length = 20)
    private String bookingCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(
                    name = "fk_bookings_user"
            )
    )
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "schedule_id",
            nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(
                    name = "fk_bookings_schedule"
            )
    )
    private Schedule schedule;

    @Column(name = "passenger_count", nullable = false)
    private Integer passengerCount;

    @Column(name = "base_fare", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseFare;

    @Column(
            name = "convenience_fee",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal convenienceFee;

    @Column(
            name = "discount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal discount;

    @Column(
            name = "total_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal totalAmount;

    @Enumerated(jakarta.persistence.EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "booked_at")
    private LocalDateTime bookedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;

    @OneToMany(
            mappedBy = "booking",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<BookingSeat> bookingSeats = new ArrayList<>();

    @OneToMany(
            mappedBy = "booking",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Passenger> passengers = new ArrayList<>();
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offer_id")
    private Offer offer;
    @OneToOne(
            mappedBy = "booking",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY
    )
    private Payment payment;

	public String getBookingCode() {
		return bookingCode;
	}

	public void setBookingCode(String bookingCode) {
		this.bookingCode = bookingCode;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Schedule getSchedule() {
		return schedule;
	}

	public void setSchedule(Schedule schedule) {
		this.schedule = schedule;
	}

	public Integer getPassengerCount() {
		return passengerCount;
	}

	public void setPassengerCount(Integer passengerCount) {
		this.passengerCount = passengerCount;
	}

	public BigDecimal getBaseFare() {
		return baseFare;
	}

	public void setBaseFare(BigDecimal baseFare) {
		this.baseFare = baseFare;
	}

	public BigDecimal getConvenienceFee() {
		return convenienceFee;
	}

	public void setConvenienceFee(BigDecimal convenienceFee) {
		this.convenienceFee = convenienceFee;
	}

	public BigDecimal getDiscount() {
		return discount;
	}

	public void setDiscount(BigDecimal discount) {
		this.discount = discount;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

	public BookingStatus getStatus() {
		return status;
	}

	public void setStatus(BookingStatus status) {
		this.status = status;
	}

	public LocalDateTime getBookedAt() {
		return bookedAt;
	}

	public void setBookedAt(LocalDateTime bookedAt) {
		this.bookedAt = bookedAt;
	}

	public LocalDateTime getCancelledAt() {
		return cancelledAt;
	}

	public void setCancelledAt(LocalDateTime cancelledAt) {
		this.cancelledAt = cancelledAt;
	}

	public String getCancellationReason() {
		return cancellationReason;
	}

	public void setCancellationReason(String cancellationReason) {
		this.cancellationReason = cancellationReason;
	}

	public List<BookingSeat> getBookingSeats() {
		return bookingSeats;
	}
	public Offer getOffer() {
	    return offer;
	}

	public void setOffer(Offer offer) {
	    this.offer = offer;
	}
	public void setBookingSeats(List<BookingSeat> bookingSeats) {
		this.bookingSeats = bookingSeats;
	}

	public List<Passenger> getPassengers() {
		return passengers;
	}

	public void setPassengers(List<Passenger> passengers) {
		this.passengers = passengers;
	}

	public Payment getPayment() {
		return payment;
	}

	public void setPayment(Payment payment) {
		this.payment = payment;
	}

	public BigDecimal getRefundAmount() {
		return refundAmount;
	}

	public void setRefundAmount(BigDecimal refundAmount) {
		this.refundAmount = refundAmount;
	}

	public String getTicketNumber() {
		return ticketNumber;
	}

	public void setTicketNumber(String ticketNumber) {
		this.ticketNumber = ticketNumber;
	}

	public LocalDateTime getConfirmedAt() {
		return confirmedAt;
	}

	public void setConfirmedAt(LocalDateTime confirmedAt) {
		this.confirmedAt = confirmedAt;
	}

	public Booking(
	        Long id,
	        LocalDateTime createdAt,
	        LocalDateTime updatedAt,
	        Long version,
	        BigDecimal refundAmount,
	        String ticketNumber,
	        LocalDateTime confirmedAt,
	        String bookingCode,
	        User user,
	        Schedule schedule,
	        Integer passengerCount,
	        BigDecimal baseFare,
	        BigDecimal convenienceFee,
	        BigDecimal discount,
	        BigDecimal totalAmount,
	        BookingStatus status,
	        LocalDateTime bookedAt,
	        LocalDateTime cancelledAt,
	        String cancellationReason,
	        List<BookingSeat> bookingSeats,
	        List<Passenger> passengers,
	        Offer offer,
	        Payment payment
	) {

	    super(
	            id,
	            createdAt,
	            updatedAt,
	            version
	    );

	    this.refundAmount = refundAmount;
	    this.ticketNumber = ticketNumber;
	    this.confirmedAt = confirmedAt;
	    this.bookingCode = bookingCode;
	    this.user = user;
	    this.schedule = schedule;
	    this.passengerCount = passengerCount;
	    this.baseFare = baseFare;
	    this.convenienceFee = convenienceFee;
	    this.discount = discount;
	    this.totalAmount = totalAmount;
	    this.status = status;
	    this.bookedAt = bookedAt;
	    this.cancelledAt = cancelledAt;
	    this.cancellationReason = cancellationReason;
	    this.bookingSeats = bookingSeats;
	    this.passengers = passengers;
	    this.offer = offer;
	    this.payment = payment;
	}

	public Booking() {
		}

	

}