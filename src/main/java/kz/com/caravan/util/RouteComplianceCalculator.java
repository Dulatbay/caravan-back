package kz.com.caravan.util;

import kz.com.caravan.client.dto.DoorEventResponse;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static kz.com.caravan.util.Constants.ZONE_ID;

@Component
public class RouteComplianceCalculator {

    private static final Map<String, List<String>> ROUTE_ZONES = Map.of(
            "med_morning", List.of("193", "12", "39"),
            "breakfast", List.of("3", "8", "194", "43"),
            "work", List.of("23", "41", "186", "185", "192", "191"),
            "lunch", List.of("3", "8", "194"),
            "dinner", List.of("3", "8", "194", "43"),
            "med_evening", List.of("193", "12", "39")
    );

    private static final Map<String, LocalTime[]> ROUTE_WINDOWS = Map.of(
            "med_morning", new LocalTime[]{LocalTime.of(5, 0), LocalTime.of(7, 0)},
            "breakfast", new LocalTime[]{LocalTime.of(6, 0), LocalTime.of(7, 30)},
            "work", new LocalTime[]{LocalTime.of(8, 0), LocalTime.of(12, 0)},
            "lunch", new LocalTime[]{LocalTime.of(12, 0), LocalTime.of(13, 45)},
            "dinner", new LocalTime[]{LocalTime.of(17, 0), LocalTime.of(19, 30)},
            "med_evening", new LocalTime[]{LocalTime.of(19, 30), LocalTime.of(21, 0)}
    );

    public double calculateCompliancePercentage(List<DoorEventResponse> events) {
        Set<String> visitedSteps = new HashSet<>();

        for (DoorEventResponse event : events) {
            if (event.getDoorIndexCode() == null || event.getEventTime() == null) continue;

            String door = event.getDoorIndexCode();
            ZonedDateTime eventTime = event.getEventTime().toInstant().atZone(ZONE_ID);
            LocalTime localTime = eventTime.toLocalTime();

            for (Map.Entry<String, List<String>> entry : ROUTE_ZONES.entrySet()) {
                String step = entry.getKey();
                if (visitedSteps.contains(step)) continue;

                if (entry.getValue().contains(door)) {
                    LocalTime[] window = ROUTE_WINDOWS.get(step);
                    if (localTime.compareTo(window[0]) >= 0 && localTime.compareTo(window[1]) <= 0) {
                        visitedSteps.add(step);
                        break;
                    }
                }
            }
        }

        return Math.round((visitedSteps.size() / 6.0) * 10000.0) / 100.0; // Rounded to 2 decimal places
    }
}
