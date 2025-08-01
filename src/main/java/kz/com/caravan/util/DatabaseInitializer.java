package kz.com.caravan.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import kz.com.caravan.client.ArtemisClient;
import kz.com.caravan.client.ArtemisClientUtils;
import kz.com.caravan.client.dto.DoorEventResponse;
import kz.com.caravan.entity.Door;
import kz.com.caravan.entity.LocalizedContent;
import kz.com.caravan.entity.Location;
import kz.com.caravan.entity.PersonDetail;
import kz.com.caravan.entity.enums.DoorType;
import kz.com.caravan.repositories.DoorRepository;
import kz.com.caravan.repositories.LocationRepository;
import kz.com.caravan.repositories.PersonDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DatabaseInitializer {
    private final ArtemisClientUtils artemisClientUtils;
    @Value("${artemis.app-key}")
    private String appKey;
    @Value("${artemis.app-secret}")
    private String appSecret;

    private final LocationRepository locationRepository;
    private final DoorRepository doorRepository;
    private final PersonDetailRepository personDetailRepository;
    private final ArtemisClient artemisClient;
    private final ObjectMapper objectMapper;

    public void initialize() {
        doorRepository.deleteAll();
        locationRepository.deleteAll();
        personDetailRepository.deleteAll();
        initializeLocations();
        initializerDoors();
        initializePersons();
    }

    private void initializePersons() {
        var locations = locationRepository.findAll();

        for (var location : locations) {
            var doors = doorRepository.findAllByLocationIn(List.of(location));
            List<String> indexCodes = doors.stream()
                    .map(Door::getIndexCode)
                    .map(Object::toString)
                    .toList();

            List<DoorEventResponse> allEvents = artemisClientUtils.fetchAllDoorEvent(
                    indexCodes,
                    null,
                    LocalDateTime.now().minusDays(30),
                    LocalDateTime.now()
            );

            for (DoorEventResponse event : allEvents) {
                if (event.getPersonId() == null || event.getPersonId().isEmpty()) {
                    continue;
                }
                var person = personDetailRepository.findByHikPersonId(event.getPersonId()).orElse(null);
                if (person == null) {
                    person = new PersonDetail();
                    person.setHikPersonId(event.getPersonId());
                    person.setHikPersonName(event.getPersonName());
                    person.setLocation(location);
                    person.setPersonType("UNKNOWN");
                    person.setPicUrl(artemisClientUtils.fetchAllPersons(event.getPersonName())
                            .stream()
                            .findFirst()
                            .filter(p -> p.getPersonPhoto() != null)
                            .map(p -> p.getPersonPhoto().picUri)
                            .orElse(null));
                    personDetailRepository.save(person);
                }
            }

        }
    }


    private void initializerDoors() {
        HashMap<String, Location> locationRuHashMap = new HashMap<>();
        locationRepository.findAll().forEach(location -> locationRuHashMap.put(location.getName().getRu(), location));

        List<Door> doors = new ArrayList<>();

        // ------- Майкудук -------
        Location maykuduk = locationRuHashMap.get("Майкудук");
        doors.add(buildDoor(195, "КПП вход", maykuduk, DoorType.ENTER));
        doors.add(buildDoor(196, "КПП выход", maykuduk, DoorType.EXIT));

        // ------- Алматы -------
        Location almaty = locationRuHashMap.get("Алматы");
        doors.add(buildDoor(39, "1 этаж вход", almaty, DoorType.ENTER));
        doors.add(buildDoor(37, "1 этаж выход", almaty, DoorType.EXIT));
        doors.add(buildDoor(41, "2 этаж вход", almaty, DoorType.ENTER));
        doors.add(buildDoor(35, "2 этаж выход", almaty, DoorType.EXIT));
        doors.add(buildDoor(23, "3 этаж вход", almaty, DoorType.ENTER));
        doors.add(buildDoor(24, "3 этаж выход", almaty, DoorType.EXIT));
        doors.add(buildDoor(43, "Венус вход", almaty, DoorType.ENTER));
        doors.add(buildDoor(50, "Венус выход", almaty, DoorType.EXIT));

        // ------- Ашыктас -------
        Location ashyktas = locationRuHashMap.get("Ашыктас");
        doors.add(buildDoor(193, "Мед", ashyktas, DoorType.UNKNOWN));
        doors.add(buildDoor(194, "Столовая", ashyktas, DoorType.UNKNOWN));
        doors.add(buildDoor(197, "КПП 1 Вход", ashyktas, DoorType.ENTER));
        doors.add(buildDoor(27, "КПП 1 Выход", ashyktas, DoorType.EXIT));
        doors.add(buildDoor(29, "Лаборатория вход", ashyktas, DoorType.ENTER));
        doors.add(buildDoor(31, "ЗПК вход", ashyktas, DoorType.ENTER));
        doors.add(buildDoor(32, "ЗПК выход", ashyktas, DoorType.EXIT));
        doors.add(buildDoor(198, "КПП 2 вход", ashyktas, DoorType.ENTER));
        doors.add(buildDoor(199, "КПП 2 выход", ashyktas, DoorType.EXIT));

        // ------- Almaly -------
        Location almaly = locationRuHashMap.get("Алмалы");
        doors.add(buildDoor(12, "Мед", almaly, DoorType.UNKNOWN));
        doors.add(buildDoor(3, "Столовая", almaly, DoorType.UNKNOWN));
        doors.add(buildDoor(8, "Столовая", almaly, DoorType.UNKNOWN));
        doors.add(buildDoor(186, "Офис", almaly, DoorType.UNKNOWN));
        doors.add(buildDoor(185, "Склад", almaly, DoorType.UNKNOWN));
        doors.add(buildDoor(89, "Завод 1 кпп Вход", almaly, DoorType.ENTER));
        doors.add(buildDoor(58, "Завод 1 кпп Выход", almaly, DoorType.EXIT));
        doors.add(buildDoor(192, "Пожарная", almaly, DoorType.UNKNOWN));
        doors.add(buildDoor(188, "Диспечерская", almaly, DoorType.UNKNOWN));
        doors.add(buildDoor(191, "Цех экстракции", almaly, DoorType.UNKNOWN));
        doors.add(buildDoor(189, "КПП 1 вход", almaly, DoorType.ENTER));
        doors.add(buildDoor(190, "КПП 1 выход", almaly, DoorType.EXIT));

        doorRepository.saveAll(doors);
    }

    private Door buildDoor(int indexCode, String nameRu, Location location, DoorType doorType) {
        return Door.builder().indexCode(indexCode).name(LocalizedContent.builder().ru(nameRu).kaz(nameRu).eng(nameRu).build()).location(location).doorType(doorType).build();
    }

    private void initializeLocations() {
        List<Location> locations = new ArrayList<>();

        locations.add(Location.builder().name(LocalizedContent.builder().ru("Алматы").kaz("Алматы").eng("Almaty").build()).build());

        locations.add(Location.builder().name(LocalizedContent.builder().ru("Ашыктас").kaz("Ашыктас").eng("Ashyktas").build()).build());

        locations.add(Location.builder().name(LocalizedContent.builder().ru("Майкудук").kaz("Майкудук").eng("Maykuduk").build()).build());
        locations.add(Location.builder().name(LocalizedContent.builder().ru("Алмалы").kaz("Алмалы").eng("Almaly").build()).build());

        locationRepository.saveAll(locations);
    }
}
