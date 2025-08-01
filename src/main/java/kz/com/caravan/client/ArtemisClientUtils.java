package kz.com.caravan.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import kz.com.caravan.client.dto.DoorEventResponse;
import kz.com.caravan.client.dto.DoorEventsRequest;
import kz.com.caravan.client.dto.PersonListRequest;
import kz.com.caravan.client.dto.PersonResponse;
import kz.com.caravan.client.dto.base.BaseResponse;
import kz.com.caravan.client.dto.base.ArtemisPaginatedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static kz.com.caravan.util.Constants.FORMATTER;
import static kz.com.caravan.util.Constants.ZONE_ID;

@RequiredArgsConstructor
@Component
public class ArtemisClientUtils {

    @Value("${artemis.app-key}")
    private String appKey;
    @Value("${artemis.app-secret}")
    private String appSecret;
    private final ObjectMapper objectMapper;
    private final ArtemisClient artemisClient;

    public List<PersonResponse> fetchAllPersons(String fullName) {
        String path = "/artemis/api/resource/v1/person/advance/personList";
        String signature = ArtemisSignatureUtil.generateSignature(appSecret, "POST", path, appKey);

        int pageNo = 1;
        int pageSize = 500;

        List<PersonResponse> allPersons = new ArrayList<>();

        while (true) {

            Map<String, Object> request = new HashMap<>();
            request.put("personName", fullName);
            request.put("pageNo", pageNo);
            request.put("pageSize", pageSize);
            Map<String, Object> payload = objectMapper.convertValue(request, Map.class);

            var response = artemisClient.getAdvancedPersonList(
                    appKey,
                    signature,
                    "x-ca-key",
                    "*/*",
                    payload
            );

            if (response == null || response.getData() == null || response.getData().getList() == null)
                break;

            var persons = response.getData().getList();
            if (persons.isEmpty()) break;

            allPersons.addAll(persons);

            if (persons.size() < pageSize) break; // последняя страница
            pageNo++;
        }

        return allPersons;
    }

    public BaseResponse<ArtemisPaginatedResponse<PersonResponse>> fetchPersonList(PersonListRequest request) {
        String path = "/artemis/api/resource/v1/person/personList";
        String signature = ArtemisSignatureUtil.generateSignature(appSecret, "POST", path, appKey);
        Map<String, Object> payload = objectMapper.convertValue(request, Map.class);
        return artemisClient.getPersonList(
                appKey,
                signature,
                "x-ca-key",
                "*/*",
                payload
        );
    }

    public BaseResponse<ArtemisPaginatedResponse<DoorEventResponse>> fetchTestDoorEvents(DoorEventsRequest request) {
        String path = "/artemis/api/acs/v1/door/events";

        String signature = ArtemisSignatureUtil.generateSignature(appSecret, "POST", path, appKey);
        Map<String, Object> payload = objectMapper.convertValue(request, Map.class);

        return artemisClient.getDoorEvents(
                appKey,
                signature,
                "x-ca-key",
                "*/*",
                payload
        );
    }

    public String getPersonImage(String url, String personId) {
        String path = "/artemis/api/resource/v1/person/picture_data";
        String signature = ArtemisSignatureUtil.generateSignature(appSecret, "POST", path, appKey);

        Map<String, Object> request = new HashMap<>();
        request.put("picUri", url);
        request.put("personId", personId);
        Map<String, Object> payload = objectMapper.convertValue(request, Map.class);

        return artemisClient.getPersonPicture(
                appKey,
                signature,
                "x-ca-key",
                "*/*",
                payload
        );
    }

    public List<DoorEventResponse> fetchAllDoorEvent(List<String> doorIndexCodes,
                                                     String personName,
                                                     LocalDateTime startTime,
                                                     LocalDateTime endTime) {

        int total = getTotalCount(doorIndexCodes, startTime, endTime);
        if (total == 0) return Collections.emptyList();

        int pageSize = 500;
        int totalPages = (int) Math.ceil(total / (double) pageSize);

        ExecutorService executor = Executors.newFixedThreadPool(20);
        Queue<DoorEventResponse> allEvents = new ConcurrentLinkedQueue<>();
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (int page = 1; page <= totalPages; page++) {
            final int currentPage = page;

            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                List<DoorEventResponse> events = fetchEventsPage(
                        doorIndexCodes, startTime, endTime, currentPage, pageSize, personName);
                allEvents.addAll(events);
            }, executor);

            futures.add(future);
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        executor.shutdown();

        return new ArrayList<>(allEvents);
    }

    private int getTotalCount(List<String> doorIndexCodes,
                              LocalDateTime startTime,
                              LocalDateTime endTime) {

        String path = "/artemis/api/acs/v1/door/events";
        String signature = ArtemisSignatureUtil.generateSignature(appSecret, "POST", path, appKey);

        DoorEventsRequest request = DoorEventsRequest.getDefault();
        request.setDoorIndexCodes(doorIndexCodes);
        request.setStartTime(startTime.atZone(ZONE_ID).format(FORMATTER));
        request.setEndTime(endTime.atZone(ZONE_ID).format(FORMATTER));
        request.setPageNo(1);
        request.setPageSize(1); // минимальный запрос

        Map<String, Object> payload = objectMapper.convertValue(request, Map.class);

        var response = artemisClient.getDoorEvents(appKey, signature, "x-ca-key", "*/*", payload);

        if (response == null || response.getData() == null) return 0;
        return response.getData().getTotal();
    }

    private List<DoorEventResponse> fetchEventsPage(List<String> doorIndexCodes,
                                                    LocalDateTime startTime,
                                                    LocalDateTime endTime,
                                                    int pageNo,
                                                    int pageSize,
                                                    String personName) {

        String path = "/artemis/api/acs/v1/door/events";
        String signature = ArtemisSignatureUtil.generateSignature(appSecret, "POST", path, appKey);

        DoorEventsRequest request = DoorEventsRequest.getDefault();
        request.setDoorIndexCodes(doorIndexCodes);
        request.setStartTime(startTime.atZone(ZONE_ID).format(FORMATTER));
        request.setEndTime(endTime.atZone(ZONE_ID).format(FORMATTER));
        request.setPageNo(pageNo);
        request.setPageSize(pageSize);
        if(personName != null) request.setPersonName(personName);

        Map<String, Object> payload = objectMapper.convertValue(request, Map.class);

        var response = artemisClient.getDoorEvents(appKey, signature, "x-ca-key", "*/*", payload);

        if (response == null || response.getData() == null || response.getData().getList() == null)
            return Collections.emptyList();

        return response.getData().getList();
    }



}
