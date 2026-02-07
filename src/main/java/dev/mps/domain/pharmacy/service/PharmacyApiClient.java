package dev.mps.domain.pharmacy.service;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.deser.FromXmlParser;
import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.pharmacy.dto.PharmacyApiRes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;

@Component
@Slf4j
public class PharmacyApiClient {

    private final String baseUrl;
    private final String serviceKey;
    private final RestTemplate restTemplate;

    private final XmlMapper xmlMapper = XmlMapper.builder()
            .configure(FromXmlParser.Feature.EMPTY_ELEMENT_AS_NULL, true)
            .build();

    public PharmacyApiClient(
            @Value("${openapi.pharmacy.base-url}") String baseUrl,
            @Value("${openapi.service-key}") String serviceKey,
            RestTemplateBuilder restTemplateBuilder
    ) {
        this.baseUrl = baseUrl;
        this.serviceKey = serviceKey;
        this.restTemplate = restTemplateBuilder
                .messageConverters(new StringHttpMessageConverter(StandardCharsets.UTF_8))
                .build();
    }

    public PharmacyApiRes fetch(int pageNo, int numOfRows) {
        String url = UriComponentsBuilder
                .fromUriString(baseUrl)
                .queryParam("serviceKey", serviceKey)
                .queryParam("pageNo", pageNo)
                .queryParam("numOfRows", numOfRows)
                .toUriString();

        try {
            String xml = restTemplate.getForObject(url, String.class);
            return xmlMapper.readValue(xml, PharmacyApiRes.class);
        } catch (Exception e) {
            log.error("API ERROR: {}", e.getClass().getSimpleName());
            throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}
