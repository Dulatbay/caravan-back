package kz.com.caravan.client.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DoorEventsRequest {
    private String startTime;
    private String endTime;
    private Integer eventType;
    private String personName;
    private List<String> doorIndexCodes;
    private Integer pageNo;
    private Integer pageSize;
    private Integer temperatureStatus;
    private Integer maskStatus;
    private String sortField;
    private Integer orderType;

    public static DoorEventsRequest getDefault() {
        DoorEventsRequest request = new DoorEventsRequest();
        request.setStartTime("2023-01-01T00:00:00Z");
        request.setEndTime("2023-12-31T23:59:59Z");
        request.setEventType(196893);
        request.setDoorIndexCodes(new ArrayList<>());
        request.setPageNo(1);
        request.setPageSize(500);
        request.setTemperatureStatus(-1);
        request.setMaskStatus(-1);
        request.setSortField("SwipeTime");
        request.setOrderType(1);
        return request;
    }
} 