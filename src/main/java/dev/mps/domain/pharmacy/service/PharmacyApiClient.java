package dev.mps.domain.pharmacy.service;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import dev.mps.common.api.BaseApiClient;
import dev.mps.domain.pharmacy.dto.PharmacyApiRes;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class PharmacyApiClient extends BaseApiClient {

    private final XmlMapper xmlMapper;

    public PharmacyApiClient(
            @Value("${openapi.pharmacy.base-url}") String baseUrl,
            @Value("${openapi.service-key}") String serviceKey,
            @Qualifier("xmlRestTemplate") RestTemplate restTemplate,
            XmlMapper xmlMapper
    ) {
        super(baseUrl, serviceKey, restTemplate);
        this.xmlMapper = xmlMapper;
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
