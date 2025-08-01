package kz.com.caravan.controller;

import kz.com.caravan.client.ArtemisClientUtils;
import kz.com.caravan.client.dto.DoorEventResponse;
import kz.com.caravan.client.dto.DoorEventsRequest;
import kz.com.caravan.client.dto.PersonListRequest;
import kz.com.caravan.client.dto.PersonResponse;
import kz.com.caravan.client.dto.base.BaseResponse;
import kz.com.caravan.client.dto.base.ArtemisPaginatedResponse;
import kz.com.caravan.dto.base.PaginatedResponse;
import kz.com.caravan.dto.request.VisitStatsRequest;
import kz.com.caravan.dto.response.LocationStats;
import kz.com.caravan.dto.response.PersonCardResponse;
import kz.com.caravan.dto.response.PersonDetailResponse;
import kz.com.caravan.dto.response.VisitStatsResponse;
import kz.com.caravan.service.ArtemisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/artemis")
public class ArtemisController {
    private final ArtemisService artemisService;
    private final ArtemisClientUtils artemisClientUtils;

    @PostMapping("/door-events")
    public VisitStatsResponse getDoorEvents(@RequestBody VisitStatsRequest request) {
        return artemisService.fetchDoorEvents(request);
    }

    @PostMapping("/test/door-events")
    public BaseResponse<ArtemisPaginatedResponse<DoorEventResponse>> getTestDoorEvents(@RequestBody DoorEventsRequest request) {
        return artemisClientUtils.fetchTestDoorEvents(request);
    }

    @PostMapping("/person-list")
    public PaginatedResponse<PersonCardResponse> getPersonList(@RequestBody PersonListRequest request) {
        return artemisService.fetchPersonList(request);
    }

    @GetMapping("/person-list/search")
    public List<PersonCardResponse> searchPerson(@RequestParam(value = "full-name") String fullName) {
        return artemisService.searchPersonList(fullName);
    }

    @GetMapping("/stats-by-location/{locationId}")
    public LocationStats getStatsByLocation(@PathVariable String locationId,
                                            @RequestParam("startTime") LocalDateTime startTime,
                                            @RequestParam("endTime") LocalDateTime endTime) {
        return artemisService.getStatsByLocation(locationId, startTime, endTime);
    }

    @PostMapping("/update-person-stats")
    public ResponseEntity<String> updateMetricsForLocation(@RequestParam String locationId) {
        artemisService.updateMetricsForLocation(locationId, LocalDate.now());
        return ResponseEntity.ok("Metrics updated successfully for location: " + locationId);
    }

    @GetMapping("/person-detail/{personId}")
    public PersonDetailResponse getPersonDetail(@PathVariable String personId) {
        return artemisService.getPersonDetail(personId);
    }

    @GetMapping("/images/{personId}")
    public ResponseEntity<byte[]> getPersonImage(@PathVariable String personId) {
        byte[] imageBytes = artemisService.getImageByPerson(personId);

        return ResponseEntity
                .ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + personId + ".jpg\"")
                .contentType(MediaType.IMAGE_JPEG)
                .body(imageBytes);
    }
}