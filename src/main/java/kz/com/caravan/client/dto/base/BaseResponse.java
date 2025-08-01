package kz.com.caravan.client.dto.base;

import lombok.Data;

@Data
public class BaseResponse<T> {
    public String code;
    public String msg;
    public T data;
}
