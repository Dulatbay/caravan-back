package kz.com.caravan.client.dto;

import lombok.Data;

@Data
public class PersonListRequest {
    private Integer pageNo;
    private Integer pageSize;
    private String personName;
}