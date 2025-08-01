package kz.com.caravan.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationStats {
    private double routingResult;       // соблюдение маршрута (%)
    private double workTimeHours;       // отработанные часы (статик)
    private double workTimePercent;     // % от нормы
    private double salary;              // у.е. (статик)
    private double productivity;        // % (статик)
    private double recognition;         // баллы (рассчитано)
    private double finalScore;          // итоговый балл
}
