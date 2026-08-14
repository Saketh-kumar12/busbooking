package com.tripnest.service;

import com.tripnest.entity.City;
import com.tripnest.entity.Route;
import com.tripnest.repository.RouteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class RouteService {
    private final RouteRepository routeRepository;
    private final CityService cityService;
    public RouteService(RouteRepository routeRepository, CityService cityService) { this.routeRepository=routeRepository; this.cityService=cityService; }

    @Transactional
    public Route createRoute(Long sourceCityId, Long destinationCityId, BigDecimal distance, String duration) {
        if (sourceCityId.equals(destinationCityId)) throw new IllegalArgumentException("Source and destination cannot be the same.");
        if (distance == null || distance.signum() <= 0) throw new IllegalArgumentException("Distance must be greater than zero.");
        if (duration == null || duration.isBlank()) throw new IllegalArgumentException("Estimated duration is required.");
        if (routeRepository.existsBySourceCityIdAndDestinationCityId(sourceCityId,destinationCityId)) throw new IllegalArgumentException("Route already exists.");
        City source=cityService.getById(sourceCityId), destination=cityService.getById(destinationCityId);
        if (!source.isActive() || !destination.isActive()) throw new IllegalArgumentException("Source and destination cities must be active.");
        Route route=new Route(); route.setSourceCity(source); route.setDestinationCity(destination); route.setDistance(distance); route.setEstimatedDuration(duration.trim()); route.setActive(true);
        return routeRepository.save(route);
    }
    @Transactional public Route updateRoute(Long id, BigDecimal distance, String duration) {
        Route route=getById(id); if(distance==null||distance.signum()<=0) throw new IllegalArgumentException("Distance must be greater than zero."); if(duration==null||duration.isBlank()) throw new IllegalArgumentException("Estimated duration is required."); route.setDistance(distance); route.setEstimatedDuration(duration.trim()); return routeRepository.save(route);
    }
    @Transactional public Route changeStatus(Long id, boolean active) { Route r=getById(id); r.setActive(active); return routeRepository.save(r); }
    @Transactional(readOnly=true) public Route getById(Long id) { return routeRepository.findById(id).orElseThrow(()->new IllegalArgumentException("Route not found.")); }
}
