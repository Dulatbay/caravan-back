package kz.com.caravan.service;

import kz.com.caravan.client.ArtemisClientUtils;
import kz.com.caravan.client.dto.DoorEventResponse;
import kz.com.caravan.client.dto.PersonListRequest;
import kz.com.caravan.client.dto.PersonResponse;
import kz.com.caravan.client.dto.base.ArtemisPaginatedResponse;
import kz.com.caravan.client.dto.base.BaseResponse;
import kz.com.caravan.dto.base.PaginatedResponse;
import kz.com.caravan.dto.request.VisitStatsRequest;
import kz.com.caravan.dto.response.*;
import kz.com.caravan.entity.Door;
import kz.com.caravan.entity.PersonDetail;
import kz.com.caravan.exceptions.DbNotFoundException;
import kz.com.caravan.repositories.DoorRepository;
import kz.com.caravan.repositories.LocationRepository;
import kz.com.caravan.repositories.PersonDetailRepository;
import kz.com.caravan.util.RouteComplianceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

import static kz.com.caravan.util.Constants.ZONE_ID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ArtemisService {
    private final LocationRepository locationRepository;
    private final DoorRepository doorRepository;
    private final ArtemisClientUtils artemisClientUtils;
    private final RouteComplianceCalculator routeComplianceCalculator;
    private final PersonDetailRepository personDetailRepository;

    public VisitStatsResponse fetchDoorEvents(VisitStatsRequest visitStatsRequest) {
        List<Door> doors = doorRepository.findAllById(visitStatsRequest.getDoorsId());
        HashMap<Integer, String> doorIndexCodeMap = doors.stream()
                .collect(Collectors.toMap(Door::getIndexCode, door -> door.getName().getLocalizedTitle(), (a, b) -> b, HashMap::new));

        var allEvents = artemisClientUtils.fetchAllDoorEvent(
                doors.stream().map(i -> i.getIndexCode().toString()).toList(),
                null,
                visitStatsRequest.getStartTime(),
                visitStatsRequest.getEndTime());

        // Статистика: Map<"MON", Map<"Office", Set<personId>>>
        Map<String, Map<String, Set<String>>> statMap = new HashMap<>();

        for (DoorEventResponse event : allEvents) {
            if (event.getEventTime() == null || event.getDoorName() == null || event.getPersonId() == null || event.getDoorIndexCode() == null)
                continue;

            String day = event.getEventTime()
                    .toInstant()
                    .atZone(ZoneId.systemDefault())
                    .getDayOfWeek()
                    .toString(); // "MONDAY"

            String shortDay = day.substring(0, 3); // "MON"
            String location = doorIndexCodeMap.get(Integer.parseInt(event.getDoorIndexCode()));

            if (location == null) {
                log.info("Location not found for door index code: {} - {}", event.getDoorIndexCode(), event.getDoorName());
                location = event.getDoorName();
            }

            String personId = event.getPersonId();

            statMap.putIfAbsent(shortDay, new HashMap<>());
            Map<String, Set<String>> locationMap = statMap.get(shortDay);
            locationMap.putIfAbsent(location, new HashSet<>());
            locationMap.get(location).add(personId);
        }


        List<VisitDayStats> result = statMap.entrySet().stream()
                .map(e -> {
                    String day = e.getKey();
                    Map<String, Set<String>> locationToPersons = e.getValue();

                    // Подсчет количества сотрудников по каждой локации
                    Map<String, Integer> locationCountMap = locationToPersons.entrySet().stream()
                            .collect(Collectors.toMap(
                                    Map.Entry::getKey,
                                    locEntry -> locEntry.getValue().size()
                            ));

                    // Объединяем все personId из всех локаций в один set, чтобы узнать общее число уникальных сотрудников
                    Set<String> uniqueEmployees = locationToPersons.values().stream()
                            .flatMap(Set::stream)
                            .collect(Collectors.toSet());

                    int totalEmployees = uniqueEmployees.size();

                    return new VisitDayStats(day, locationCountMap, totalEmployees);
                })
                .toList();


        return new VisitStatsResponse(result);
    }


    public List<PersonCardResponse> searchPersonList(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name must not be empty");
        }

        var persons = personDetailRepository.findByHikPersonNameContainingIgnoreCase(fullName);


        return persons.stream()
                .map(p -> {
                    PersonCardResponse response = new PersonCardResponse();
                    response.setPersonId(p.getHikPersonId());
                    response.setName(p.getHikPersonName());
                    response.setType(p.getPersonType());
                    response.setPhoto(p.getPicUrl());
                    response.setSalary(p.getSalary());
                    response.setLocationName(p.getLocation().getName().getLocalizedTitle());
                    response.setRouteTracking(p.getRouteTracking());
                    response.setWorkingHours(p.getWorkingHours());
                    response.setProductivity(p.getProductivity());
                    response.setRecognition(p.getRecognition());
                    response.setFinalScore(p.getFinalScore());
                    return response;
                })
                .toList();
    }


    public LocationStats getStatsByLocation(String locationId,
                                            LocalDateTime startTime,
                                            LocalDateTime endTime) {

        var location = locationRepository.findById(locationId)
                .orElseThrow(() -> new DbNotFoundException(HttpStatus.NOT_FOUND,
                        "Location not found with id: " + locationId,
                        "Location not found"));

        var allDoorEvents = artemisClientUtils.fetchAllDoorEvent(
                doorRepository.findAllByLocationIn(List.of(location)).stream()
                        .map(door -> door.getIndexCode().toString())
                        .toList(),
                null,
                startTime,
                endTime
        );

        // 1. Соблюдение маршрута (динамически)
        double compliancePercentage = routeComplianceCalculator.calculateCompliancePercentage(allDoorEvents);

        // 2. Рабочее время (статично, допустим 140 часов в месяц)
        double workTimeHours = 140.0;
        double maxWorkHours = 160.0;
        double workTimePercent = (workTimeHours / maxWorkHours) * 100.0;

        // 3. Производительность (статично)
        double productivity = 85.0;

        // 4. Зарплата (статично)
        double salary = 1250.0;

        // 5. Признание
        double recognition;
        if (salary < 1100) {
            recognition = 20.0;
        } else if (salary <= 1300) {
            recognition = 50.0;
        } else {
            recognition = 80.0;
        }

        // 6. Итоговый балл
        double finalScore =
                0.3 * compliancePercentage +
                        0.25 * workTimePercent +
                        0.25 * productivity +
                        0.2 * recognition;

        finalScore = Math.round(finalScore * 100.0) / 100.0;

        return LocationStats.builder()
                .routingResult(Math.round(compliancePercentage * 100.0) / 100.0)
                .workTimeHours(workTimeHours)
                .workTimePercent(Math.round(workTimePercent * 100.0) / 100.0)
                .salary(salary)
                .productivity(productivity)
                .recognition(recognition)
                .finalScore(finalScore)
                .build();
    }

    public void updateMetricsForLocation(String locationId, LocalDate endDate) {
        var location = locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Location not found"));

        List<String> indexCodes = doorRepository.findAllByLocationIn(List.of(location)).stream()
                .map(door -> door.getIndexCode().toString())
                .toList();

        LocalDate startDate = endDate.minusDays(30);

        List<DoorEventResponse> allEvents = artemisClientUtils.fetchAllDoorEvent(
                indexCodes,
                null,
                startDate.atStartOfDay(),
                endDate.plusDays(1).atStartOfDay()
        );

        // Group by personId -> date -> events
        Map<String, Map<LocalDate, List<DoorEventResponse>>> eventsByPerson = allEvents.stream()
                .filter(e -> e.getPersonId() != null)
                .collect(Collectors.groupingBy(
                        DoorEventResponse::getPersonId,
                        Collectors.groupingBy(e -> ZonedDateTime.ofInstant(
                                e.getEventTime().toInstant(), ZONE_ID).toLocalDate())
                ));

        List<PersonDetail> people = personDetailRepository.findAllByLocation(location);

        for (PersonDetail person : people) {
            String personId = person.getHikPersonId();
            Map<LocalDate, List<DoorEventResponse>> personEvents = eventsByPerson.getOrDefault(personId, Map.of());

            List<Double> trackingList = new ArrayList<>();
            List<Double> workingList = new ArrayList<>();

            for (var entry : personEvents.entrySet()) {
                double tracking = routeComplianceCalculator.calculateCompliancePercentage(entry.getValue());
                double hours = calculateWorkingHours(entry.getValue());
                trackingList.add(tracking);
                workingList.add(hours);
            }

            double avgTracking = trackingList.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            double avgHours = workingList.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);

            double productivity = 85.0;
            double salary = person.getSalary() != null ? person.getSalary() : 0.0;

            double recognition;
            if (salary < 1100) recognition = 20.0;
            else if (salary <= 1300) recognition = 50.0;
            else recognition = 80.0;

            double finalScore = 0.3 * avgTracking +
                    0.25 * (avgHours / 160.0) * 100 +
                    0.25 * productivity +
                    0.2 * recognition;

            person.setRouteTracking(round(avgTracking));
            person.setWorkingHours(round(avgHours));
            person.setProductivity(productivity);
            person.setRecognition(recognition);
            person.setFinalScore(round(finalScore));
            person.setLastUpdated(endDate);
        }

        personDetailRepository.saveAll(people);
    }

    private double calculateWorkingHours(List<DoorEventResponse> events) {
        if (events.isEmpty()) return 0.0;

        List<ZonedDateTime> times = events.stream()
                .map(e -> e.getEventTime().toInstant().atZone(ZONE_ID))
                .sorted()
                .toList();

        ZonedDateTime first = times.getFirst();
        ZonedDateTime last = times.getLast();

        long minutes = Duration.between(first, last).toMinutes();

        return Math.max(minutes, 0) / 60.0; // в часах
    }


    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public byte[] getImageByPerson(String personId) {
        var person = personDetailRepository.findByHikPersonId(personId)
                .orElseThrow(() -> new DbNotFoundException(HttpStatus.NOT_FOUND,
                        "Person not found with id: " + personId,
                        "Person not found"));
        String base64 = artemisClientUtils.getPersonImage(person.getPicUrl(), personId); // передай picUri если нужно

        // Удаляем префикс типа "data:image/jpeg;base64," если он есть
        if (base64.contains(",")) {
            base64 = base64.substring(base64.indexOf(",") + 1);
        }

        // Декодируем base64 в байты
        return Base64.getDecoder().decode(base64);
    }

    public PersonDetailResponse getPersonDetail(String personId) {
        PersonDetail personDetail = personDetailRepository.findByHikPersonId(personId)
                .orElseThrow(() -> new DbNotFoundException(HttpStatus.NOT_FOUND,
                        "Person not found with id: " + personId,
                        "Person not found"));

        var indexCodes = doorRepository.findAllByLocationIn(List.of(personDetail.getLocation()))
                .stream()
                .map(door -> door.getIndexCode().toString())
                .toList();

        PersonDetailResponse response = new PersonDetailResponse();
        response.setName(personDetail.getHikPersonName());
        response.setType(personDetail.getPersonType());
        response.setLocationName(personDetail.getLocation().getName().getLocalizedTitle());
        response.setRouteTracking(personDetail.getRouteTracking());
        response.setWorkingHours(personDetail.getWorkingHours());
        response.setProductivity(personDetail.getProductivity());
        response.setRecognition(personDetail.getRecognition());
        response.setFinalScore(personDetail.getFinalScore());
        response.setSalary(personDetail.getSalary());
        response.setHikPersonId(personDetail.getHikPersonId());
        response.setLastUpdated(personDetail.getLastUpdated() != null ?
                personDetail.getLastUpdated().toString() : "Не обновлялся");

//        var startTime = LocalDate.now().atStartOfDay();
//        var endTime = LocalDate.now().plusDays(1).atStartOfDay();

        var startTime = LocalDate.now().minusDays(1).atStartOfDay();
        var endTime = LocalDate.now().atStartOfDay();

        var events = artemisClientUtils.fetchAllDoorEvent(indexCodes,
                personDetail.getHikPersonName(),
                startTime,
                endTime
        );

        List<PersonDetailResponse.Event> lastEvents = events.stream()
                .map(event -> {
                    PersonDetailResponse.Event e = new PersonDetailResponse.Event();
                    e.setDoorName(event.getDoorName());
                    e.setDoorIndexCode(event.getDoorIndexCode());
                    e.setEventTime(event.getEventTime().toInstant().atZone(ZONE_ID).toLocalDateTime().toString());
                    return e;
                })
                .toList();
        response.setLastEvents(lastEvents);

        return response;
    }

    public PaginatedResponse<PersonCardResponse> fetchPersonList(PersonListRequest request) {
        var pageRequest = PageRequest.of(request.getPageNo(), request.getPageSize());
        var persons = personDetailRepository.findAll(pageRequest);

        return new PaginatedResponse<>(persons
                .map(p -> {
                    PersonCardResponse response = new PersonCardResponse();
                    response.setPersonId(p.getHikPersonId());
                    response.setName(p.getHikPersonName());
                    response.setType(p.getPersonType());
                    response.setPhoto(p.getPicUrl());
                    response.setSalary(p.getSalary());
                    response.setLocationName(p.getLocation().getName().getLocalizedTitle());
                    response.setRouteTracking(p.getRouteTracking());
                    response.setWorkingHours(p.getWorkingHours());
                    response.setProductivity(p.getProductivity());
                    response.setRecognition(p.getRecognition());
                    response.setFinalScore(p.getFinalScore());
                    return response;
                }));
    }
}