package dev.mps.domain.medicine.service;

import dev.mps.common.api.BaseApiClient;
import dev.mps.domain.medicine.dto.MedicineApiRes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class MedicineApiClient extends BaseApiClient {

    public MedicineApiClient(
            @Value("${openapi.medicine.base-url}") String baseUrl,
            @Value("${openapi.service-key}") String serviceKey,
            RestTemplate restTemplate
    ) {
        super(baseUrl, serviceKey, restTemplate);
    }


    public MedicineApiRes fetch(int pageNo, int numOfRows) {
        try {
            String url = buildUrl(pageNo, numOfRows);
            return restTemplate.getForObject(url, MedicineApiRes.class);
        } catch (Exception e) {
            throw apiError(e);
        }
    }
}

