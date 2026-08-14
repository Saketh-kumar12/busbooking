package com.tripnest.dto.schedule;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public class ScheduleSearchRequest {

    @NotNull(message = "Source city is required")
    @Positive(message = "Source city ID must be positive")
    private Long sourceCityId;

    @NotNull(message = "Destination city is required")
    @Positive(message = "Destination city ID must be positive")
    private Long destinationCityId;

    @NotNull(message = "Travel date is required")
    @FutureOrPresent(
            message = "Travel date cannot be in the past"
    )
    private LocalDate travelDate;

    public ScheduleSearchRequest() {
    }

    public Long getSourceCityId() {
        return sourceCityId;
    }

    public void setSourceCityId(Long sourceCityId) {
        this.sourceCityId = sourceCityId;
    }

    public Long getDestinationCityId() {
        return destinationCityId;
    }

    public void setDestinationCityId(
            Long destinationCityId
    ) {
        this.destinationCityId =
                destinationCityId;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(
            LocalDate travelDate
    ) {
        this.travelDate = travelDate;
    }
}