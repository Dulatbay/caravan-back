package kz.com.caravan.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VisitDayStats {
    private String day; // Например: "MON", "TUE"
    private Map<String, Integer> locations; // {"Офис": 12, "Мед пункт": 3}
    private Integer totalEmployees; // Общее количество сотрудников, посетивших офис в этот день
}
