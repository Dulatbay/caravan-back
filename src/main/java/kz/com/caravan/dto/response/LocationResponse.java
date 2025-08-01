package kz.com.caravan.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LocationResponse {
    private String id;
    private String name;
}