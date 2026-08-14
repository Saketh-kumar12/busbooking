package com.tripnest.dto.bus;

public class BusResponse {

    private Long id;
    private String busNumber;
    private String busName;
    private String busType;
    private Integer seatCapacity;
    private String status;
    private Boolean active;

    public BusResponse() {
    }

    public BusResponse(
            Long id,
            String busNumber,
            String busName,
            String busType,
            Integer seatCapacity,
            String status,
            Boolean active
    ) {
        this.id = id;
        this.busNumber = busNumber;
        this.busName = busName;
        this.busType = busType;
        this.seatCapacity = seatCapacity;
        this.status = status;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getBusType() {
        return busType;
    }

    public void setBusType(String busType) {
        this.busType = busType;
    }

    public Integer getSeatCapacity() {
        return seatCapacity;
    }

    public void setSeatCapacity(Integer seatCapacity) {
        this.seatCapacity = seatCapacity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}