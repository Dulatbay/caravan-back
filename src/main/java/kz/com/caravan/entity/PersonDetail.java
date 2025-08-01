package kz.com.caravan.entity;

import lombok.*;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.LocalDate;

@Document(collection = PersonDetail.COLLECTION_NAME)
@Accessors(chain = true)
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PersonDetail {
    public static final String COLLECTION_NAME = "person-detail";

    @MongoId(FieldType.OBJECT_ID)
    private String id;

    private String hikPersonId;
    private String hikPersonName;
    private String personType;
    private Double salary;
    private String picUrl;

    @DBRef
    private Location location; // todo: было несколько локаций

    private Double routeTracking; // %
    private Double workingHours; // часы/мес
    private Double productivity; // %
    private Double recognition; // баллы
    private Double finalScore; // итоговый балл
    private Integer totalLateArrivals; // общее количество опозданий
    private LocalDate lastUpdated; // дата последнего обновления
}
