package kz.com.caravan.dto.request;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class VisitStatsRequest {
    private List<String> doorsId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
