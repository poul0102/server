package dev.mps.domain.medicine.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.medicine.dto.MedicineApiResDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class MedicineApiClient {

    private final String baseUrl;
    private final String serviceKey;
    private final RestTemplate restTemplate = new RestTemplate();

    public MedicineApiClient(
            @Value("${openapi.medicine.base-url}") String baseUrl,
            @Value("${openapi.medicine.service-key}") String serviceKey
    ) {
        this.baseUrl = baseUrl;
        this.serviceKey = serviceKey;
    }


    public MedicineApiResDto fetch(int pageNo, int numOfRows) {
        try {
            String url = UriComponentsBuilder
                    .fromUriString(baseUrl)
                    .queryParam("serviceKey", serviceKey)
                    .queryParam("pageNo", pageNo)
                    .queryParam("numOfRows", numOfRows)
                    .queryParam("type", "json")
                    .toUriString();

            return restTemplate.getForObject(url, MedicineApiResDto.class);
        } catch (Exception e) {
            throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}

