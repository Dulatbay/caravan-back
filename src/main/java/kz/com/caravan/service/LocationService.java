package kz.com.caravan.service;

import kz.com.caravan.dto.response.DoorResponse;
import kz.com.caravan.dto.response.LocationResponse;
import kz.com.caravan.exceptions.DbNotFoundException;
import kz.com.caravan.repositories.DoorRepository;
import kz.com.caravan.repositories.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationService {
    private final LocationRepository locationRepository;
    private final DoorRepository doorRepository;

    public List<LocationResponse> getAllLocations() {
        var locations = locationRepository.findAll();
        return locations.stream()
                .map(location -> LocationResponse.builder()
                        .id(location.getId())
                        .name(location.getName().getLocalizedTitle())
                        .build())
                .toList();
    }

    public List<DoorResponse> getDoorsByLocation(String locationId) {
        var locations = locationRepository.findById(locationId)
                .orElseThrow(() -> new DbNotFoundException(HttpStatus.NOT_FOUND, "Location not found", "Location with id " + locationId + " does not exist"));
        var doors = doorRepository.findAllByLocationIn(List.of(locations));
        return doors.stream().map(door -> {
            var doorResponse = new DoorResponse();
            doorResponse.setId(door.getId());
            doorResponse.setName(door.getName().getLocalizedTitle());
            doorResponse.setLocationId(door.getLocation().getId());
            return doorResponse;
        }).toList();
    }
} 