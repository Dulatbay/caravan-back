package kz.com.caravan.repositories;

import kz.com.caravan.entity.Door;
import kz.com.caravan.entity.Location;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DoorRepository extends MongoRepository<Door, String> {
    List<Door> findAllByLocationIn(List<Location> locations);
}
