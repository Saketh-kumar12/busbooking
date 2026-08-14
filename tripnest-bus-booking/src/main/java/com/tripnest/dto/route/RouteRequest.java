package com.tripnest.dto.route;

import jakarta.validation.constraints.NotNull;

public class RouteRequest {

    @NotNull(message = "Source city is required")
    private Long sourceCityId;

    @NotNull(message = "Destination city is required")
    private Long destinationCityId;

    public RouteRequest() {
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
}