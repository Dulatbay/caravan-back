package kz.com.caravan.entity;


import lombok.*;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Document(collection = Location.COLLECTION_NAME)
@Accessors(chain = true)
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Location {
    public static final String COLLECTION_NAME = "location";

    @MongoId(FieldType.OBJECT_ID)
    private String id;

    private LocalizedContent name;
}
