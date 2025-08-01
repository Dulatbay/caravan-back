package kz.com.caravan.client;

import kz.com.caravan.client.dto.base.BaseResponse;
import kz.com.caravan.client.dto.DoorEventResponse;
import kz.com.caravan.client.dto.base.ArtemisPaginatedResponse;
import kz.com.caravan.client.dto.PersonResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

@FeignClient(
        name = "artemisClient",
        url = "${artemis.base-url}",
        configuration = InsecureFeignConfig.class
)
public interface ArtemisClient {
    @PostMapping(
            value = "/artemis/api/acs/v1/door/events")
    BaseResponse<ArtemisPaginatedResponse<DoorEventResponse>> getDoorEvents(
            @RequestHeader("x-ca-key") String appKey,
            @RequestHeader("x-ca-signature") String signature,
            @RequestHeader("x-ca-signature-headers") String signatureHeaders,
            @RequestHeader("Accept") String accept,
            @RequestBody Map<String, Object> payload
    );

    @PostMapping(
            value = "/artemis/api/resource/v1/person/personList"
    )
    BaseResponse<ArtemisPaginatedResponse<PersonResponse>> getPersonList(
            @RequestHeader("x-ca-key") String appKey,
            @RequestHeader("x-ca-signature") String signature,
            @RequestHeader("x-ca-signature-headers") String signatureHeaders,
            @RequestHeader("Accept") String accept,
            @RequestBody Map<String, Object> payload
    );

    @PostMapping(
            value = "/artemis/api/resource/v1/person/advance/personList"
    )
    BaseResponse<ArtemisPaginatedResponse<PersonResponse>> getAdvancedPersonList(
            @RequestHeader("x-ca-key") String appKey,
            @RequestHeader("x-ca-signature") String signature,
            @RequestHeader("x-ca-signature-headers") String signatureHeaders,
            @RequestHeader("Accept") String accept,
            @RequestBody Map<String, Object> payload
    );

    @PostMapping(
            value = "/artemis/api/resource/v1/person/picture_data"
    )
    String getPersonPicture(
            @RequestHeader("x-ca-key") String appKey,
            @RequestHeader("x-ca-signature") String signature,
            @RequestHeader("x-ca-signature-headers") String signatureHeaders,
            @RequestHeader("Accept") String accept,
            @RequestBody Map<String, Object> payload
    );
} 