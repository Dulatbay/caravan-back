package kz.com.caravan.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class PersonDetailResponse {
    private String name;
    private String type;
    private String locationName;
    private String hikPersonId;

    private Double routeTracking; // %
    private Double workingHours; // часы/мес
    private Double productivity; // %
    private Double recognition; // баллы
    private Double finalScore; // итоговый балл
    private String lastUpdated; // дата последнего обновления
    private Double salary;
    private List<Event> lastEvents; // последние события

    @Data
    public static class Event {
        private String doorName;
        private String doorIndexCode;
        private String eventTime;
    }
}
