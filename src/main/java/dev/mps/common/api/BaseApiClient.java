package dev.mps.common.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
public abstract class BaseApiClient {

    protected final String baseUrl;
    protected final String serviceKey;
    protected final RestTemplate restTemplate;

    protected BaseApiClient(String baseUrl, String serviceKey, RestTemplate restTemplate) {
        this.baseUrl = baseUrl;
        this.serviceKey = serviceKey;
        this.restTemplate = restTemplate;
    }

    protected String buildUrl(int pageNo, int numOfRows) {
        return UriComponentsBuilder
                .fromUriString(baseUrl)
                .queryParam("serviceKey", serviceKey)
                .queryParam("pageNo", pageNo)
                .queryParam("numOfRows", numOfRows)
                .toUriString();
    }

    protected CustomException apiError(Exception e) {
        log.error("API ERROR:", e);

        if (e instanceof RestClientException) {
            return new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        if (e instanceof JsonProcessingException) {
            return new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        return new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
    }

}
