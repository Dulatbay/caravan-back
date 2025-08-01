package kz.com.caravan.client.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.Date;

@Data
public class PersonResponse {
    public String personId;
    public String personCode;
    public String orgIndexCode;
    public String personName;
    public String personFamilyName;
    public String personGivenName;
    public int gender;
    public String phoneNo;
    public PersonPhoto personPhoto;
    public String email;
    public String remark;
    public Date beginTime;
    public Date endTime;
    public ArrayList<CustomField> customFieldList;

    @Data
    public static class CustomField{
        public String id;
        public String customFiledName;
        public String customFieldName;
        public int customFieldType;
        public String customFieldValue;
    }

    @Data
    public static class PersonPhoto{
        public String picUri;
    }

}
