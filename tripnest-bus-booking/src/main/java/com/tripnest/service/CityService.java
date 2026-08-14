package com.tripnest.service;

import com.tripnest.entity.City;
import com.tripnest.repository.CityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CityService {

    private final CityRepository cityRepository;

    public CityService(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    @Transactional(readOnly = true)
    public City getById(Long id) {

        return cityRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "City not found."
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<City> getActiveCities() {

        return cityRepository
                .findByActiveTrueOrderByNameAsc();
    }

    @Transactional
    public City createCity(
            String name,
            String state
    ) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("City name is required.");
        }
        if (state == null || state.isBlank()) {
            throw new IllegalArgumentException("State is required.");
        }
        name = name.trim();
        state = state.trim();
        if (name.length() > 100 || state.length() > 100) {
            throw new IllegalArgumentException("City name and state must not exceed 100 characters.");
        }

        if (cityRepository
                .existsByNameIgnoreCaseAndStateIgnoreCase(
                        name,
                        state
                )) {

            throw new IllegalArgumentException(
                    "City already exists."
            );
        }

        City city = new City();

        city.setName(name);
        city.setState(state);
        city.setActive(true);

        return cityRepository.save(city);
    }

    @Transactional
    public City changeStatus(Long id, boolean active) { City city=getById(id); city.setActive(active); return cityRepository.save(city); }

    @Transactional
    public City deactivateCity(Long id) {

        City city = getById(id);

        city.setActive(false);

        return cityRepository.save(city);
    }
}