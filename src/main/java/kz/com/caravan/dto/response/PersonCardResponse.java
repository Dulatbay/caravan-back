package kz.com.caravan.dto.response;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PersonCardResponse {
    private String personId;
    private String name;
    private String type;
    private String photo;
    private String locationName;

    private Double salary;
    private Double routeTracking; // %
    private Double workingHours; // часы/мес
    private Double productivity; // %
    private Double recognition; // баллы
    private Double finalScore; // итоговый балл
    private LocalDate lastUpdated; // дата последнего обновления
}
