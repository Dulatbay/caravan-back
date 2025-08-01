package kz.com.caravan.client.dto;

import lombok.Data;

import java.util.Date;

@Data
public class DoorEventResponse {
    public String eventId;
    public int eventType;
    public Date eventTime;
    public String personId;
    public String personName;
    public String personType;
    public String doorName;
    public String doorIndexCode;
    public String cardNo;
    public int checkInAndOutType;
    public String picUri;
    public Date deviceTime;
    public String temperatureData;
    public int temperatureStatus;
    public int wearMaskStatus;
    public String readerIndexCode;
    public String readerName;
}
