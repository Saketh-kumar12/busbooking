package com.tripnest.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(
        name = "routes",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_routes_source_destination",
                        columnNames = {
                                "source_city_id",
                                "destination_city_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_routes_source",
                        columnList = "source_city_id"
                ),
                @Index(
                        name = "idx_routes_destination",
                        columnList = "destination_city_id"
                ),
                @Index(
                        name = "idx_routes_active",
                        columnList = "active"
                )
        }
)
public class Route extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "source_city_id",
            nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(
                    name = "fk_routes_source_city"
            )
    )
    private City sourceCity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "destination_city_id",
            nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(
                    name = "fk_routes_destination_city"
            )
    )
    private City destinationCity;

    @Column(name = "distance", nullable = false, precision = 10, scale = 2)
    private BigDecimal distance;

    @Column(name = "estimated_duration", nullable = false, length = 30)
    private String estimatedDuration;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @OneToMany(
            mappedBy = "route",
            fetch = FetchType.LAZY
    )
    private List<Schedule> schedules = new ArrayList<>();

	public City getSourceCity() {
		return sourceCity;
	}

	public void setSourceCity(City sourceCity) {
		this.sourceCity = sourceCity;
	}

	public City getDestinationCity() {
		return destinationCity;
	}

	public void setDestinationCity(City destinationCity) {
		this.destinationCity = destinationCity;
	}

	public BigDecimal getDistance() {
		return distance;
	}

	public void setDistance(BigDecimal distance) {
		this.distance = distance;
	}

	public String getEstimatedDuration() {
		return estimatedDuration;
	}

	public void setEstimatedDuration(String estimatedDuration) {
		this.estimatedDuration = estimatedDuration;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public List<Schedule> getSchedules() {
		return schedules;
	}

	public void setSchedules(List<Schedule> schedules) {
		this.schedules = schedules;
	}

	public Route(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version, City sourceCity,
			City destinationCity, BigDecimal distance, String estimatedDuration, boolean active,
			List<Schedule> schedules) {
		super(id, createdAt, updatedAt, version);
		this.sourceCity = sourceCity;
		this.destinationCity = destinationCity;
		this.distance = distance;
		this.estimatedDuration = estimatedDuration;
		this.active = active;
		this.schedules = schedules;
	}

	public Route() {
		}


}