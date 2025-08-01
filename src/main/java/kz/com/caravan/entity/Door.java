package kz.com.caravan.entity;


import kz.com.caravan.entity.enums.DoorType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Document(collection = Door.COLLECTION_NAME)
@Accessors(chain = true)
@Setter
@Getter
@Builder
public class Door {
    public static final String COLLECTION_NAME = "doors";

    @MongoId(FieldType.OBJECT_ID)
    private String id;

    private Integer indexCode;
    private LocalizedContent name;

    private DoorType doorType;

    @DBRef
    private Location location;
}
