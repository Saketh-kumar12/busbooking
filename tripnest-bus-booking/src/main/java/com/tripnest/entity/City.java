package com.tripnest.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
        name = "cities",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_cities_name_state",
                        columnNames = {"name", "state"}
                )
        },
        indexes = {
                @Index(name = "idx_cities_name", columnList = "name"),
                @Index(name = "idx_cities_active", columnList = "active")
        }
)
public class City extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "state", nullable = false, length = 100)
    private String state;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @OneToMany(
            mappedBy = "sourceCity",
            fetch = FetchType.LAZY
    )
    private List<Route> sourceRoutes = new ArrayList<>();

    @OneToMany(
            mappedBy = "destinationCity",
            fetch = FetchType.LAZY
    )
    private List<Route> destinationRoutes = new ArrayList<>();

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public List<Route> getSourceRoutes() {
		return sourceRoutes;
	}

	public void setSourceRoutes(List<Route> sourceRoutes) {
		this.sourceRoutes = sourceRoutes;
	}

	public List<Route> getDestinationRoutes() {
		return destinationRoutes;
	}

	public void setDestinationRoutes(List<Route> destinationRoutes) {
		this.destinationRoutes = destinationRoutes;
	}

	public City(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version, String name, String state,
			boolean active, List<Route> sourceRoutes, List<Route> destinationRoutes) {
		super(id, createdAt, updatedAt, version);
		this.name = name;
		this.state = state;
		this.active = active;
		this.sourceRoutes = sourceRoutes;
		this.destinationRoutes = destinationRoutes;
	}

	public City() {
		}



}