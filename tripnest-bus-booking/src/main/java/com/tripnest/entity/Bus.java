package com.tripnest.entity;

import com.tripnest.enums.BusStatus;
import com.tripnest.enums.BusType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(
        name = "buses",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_buses_bus_number",
                        columnNames = "bus_number"
                )
        },
        indexes = {
                @Index(name = "idx_buses_operator", columnList = "operator_name"),
                @Index(name = "idx_buses_status", columnList = "status"),
                @Index(name = "idx_buses_type", columnList = "bus_type")
        }
)
public class Bus extends BaseEntity {

    @Column(name = "bus_number", nullable = false, length = 30)
    private String busNumber;

    @Column(name = "bus_name", nullable = false, length = 100)
    private String busName;

    @Column(name = "operator_name", nullable = false, length = 100)
    private String operatorName;

    @Enumerated(EnumType.STRING)
    @Column(name = "bus_type", nullable = false, length = 30)
    private BusType busType;

    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BusStatus status = BusStatus.ACTIVE;

    @Column(name = "amenities", columnDefinition = "TEXT")
    private String amenities;

    @OneToMany(
            mappedBy = "bus",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Seat> seats = new ArrayList<>();

    @OneToMany(
            mappedBy = "bus",
            fetch = FetchType.LAZY
    )
    private List<Schedule> schedules = new ArrayList<>();

	public String getBusNumber() {
		return busNumber;
	}

	public void setBusNumber(String busNumber) {
		this.busNumber = busNumber;
	}

	public String getBusName() {
		return busName;
	}

	public void setBusName(String busName) {
		this.busName = busName;
	}

	public String getOperatorName() {
		return operatorName;
	}

	public void setOperatorName(String operatorName) {
		this.operatorName = operatorName;
	}

	public BusType getBusType() {
		return busType;
	}

	public void setBusType(BusType busType) {
		this.busType = busType;
	}

	public Integer getTotalSeats() {
		return totalSeats;
	}

	public void setTotalSeats(Integer totalSeats) {
		this.totalSeats = totalSeats;
	}

	public BusStatus getStatus() {
		return status;
	}

	public void setStatus(BusStatus status) {
		this.status = status;
	}

	public String getAmenities() {
		return amenities;
	}

	public void setAmenities(String amenities) {
		this.amenities = amenities;
	}

	public List<Seat> getSeats() {
		return seats;
	}

	public void setSeats(List<Seat> seats) {
		this.seats = seats;
	}

	public List<Schedule> getSchedules() {
		return schedules;
	}

	public void setSchedules(List<Schedule> schedules) {
		this.schedules = schedules;
	}

	public Bus(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version, String busNumber,
			String busName, String operatorName, BusType busType, Integer totalSeats, BusStatus status,
			String amenities, List<Seat> seats, List<Schedule> schedules) {
		super(id, createdAt, updatedAt, version);
		this.busNumber = busNumber;
		this.busName = busName;
		this.operatorName = operatorName;
		this.busType = busType;
		this.totalSeats = totalSeats;
		this.status = status;
		this.amenities = amenities;
		this.seats = seats;
		this.schedules = schedules;
	}

	public Bus() {
		super();
	}

	public Bus(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version) {
		super(id, createdAt, updatedAt, version);
	}



}