package kz.com.caravan.repositories;

import kz.com.caravan.entity.Location;
import kz.com.caravan.entity.PersonDetail;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface PersonDetailRepository extends MongoRepository<PersonDetail, String> {
    Optional<PersonDetail> findByHikPersonId(String hikPersonId);
    List<PersonDetail> findAllByLocation(Location location);
    List<PersonDetail> findByHikPersonNameContainingIgnoreCase(String fullName);
}
