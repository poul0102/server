package dev.mps.domain.pharmacy.service;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import dev.mps.common.api.BaseApiClient;
import dev.mps.domain.pharmacy.dto.PharmacyApiRes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;

@Component
public class PharmacyApiClient extends BaseApiClient {

    private final XmlMapper xmlMapper = new XmlMapper();

    public PharmacyApiClient(
            @Value("${openapi.pharmacy.base-url}") String baseUrl,
            @Value("${openapi.service-key}") String serviceKey
    ) {
        super(baseUrl, serviceKey, xmlRestTemplate());
    }

    private static RestTemplate xmlRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getMessageConverters().add(0, new StringHttpMessageConverter(StandardCharsets.UTF_8));
        return restTemplate;
    }

    public PharmacyApiRes fetch(int pageNo, int numOfRows) {
        try {
            String url = buildUrl(pageNo, numOfRows);
            String xml = restTemplate.getForObject(url, String.class);
            return xmlMapper.readValue(xml, PharmacyApiRes.class);
        } catch (Exception e) {
            throw apiError(e);
        }
    }
}
