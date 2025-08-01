package kz.com.caravan.controller;

import kz.com.caravan.config.validators.ValidObjectId;
import kz.com.caravan.dto.response.DoorResponse;
import kz.com.caravan.dto.response.LocationResponse;
import kz.com.caravan.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/location")
public class LocationController {
    private final LocationService locationService;

    @Autowired
    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/all")
    public List<LocationResponse> getAllLocations() {
        return locationService.getAllLocations();
    }

    @GetMapping("/{locationId}/doors")
    public List<DoorResponse> getDoorsByLocation(@PathVariable
                                                 @ValidObjectId String locationId) {
        return locationService.getDoorsByLocation(locationId);
    }
} 