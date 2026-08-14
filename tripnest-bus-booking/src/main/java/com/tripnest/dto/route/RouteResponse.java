package com.tripnest.dto.route;

public class RouteResponse {

    private Long id;

    private Long sourceCityId;
    private String sourceCityName;

    private Long destinationCityId;
    private String destinationCityName;

    public RouteResponse() {
    }

    public RouteResponse(
            Long id,
            Long sourceCityId,
            String sourceCityName,
            Long destinationCityId,
            String destinationCityName
    ) {
        this.id = id;
        this.sourceCityId = sourceCityId;
        this.sourceCityName = sourceCityName;
        this.destinationCityId = destinationCityId;
        this.destinationCityName = destinationCityName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSourceCityId() {
        return sourceCityId;
    }

    public void setSourceCityId(Long sourceCityId) {
        this.sourceCityId = sourceCityId;
    }

    public String getSourceCityName() {
        return sourceCityName;
    }

    public void setSourceCityName(String sourceCityName) {
        this.sourceCityName = sourceCityName;
    }

    public Long getDestinationCityId() {
        return destinationCityId;
    }

    public void setDestinationCityId(Long destinationCityId) {
        this.destinationCityId = destinationCityId;
    }

    public String getDestinationCityName() {
        return destinationCityName;
    }

    public void setDestinationCityName(
            String destinationCityName
    ) {
        this.destinationCityName =
                destinationCityName;
    }
}