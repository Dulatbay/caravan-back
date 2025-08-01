package kz.com.caravan.client.dto.base;

import lombok.Data;

import java.util.ArrayList;

@Data
public class ArtemisPaginatedResponse<T>{
    public int total;
    public int pageNo;
    public int pageSize;
    public ArrayList<T> list;
}
