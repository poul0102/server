package dev.mps.domain.medicine.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.medicine.dto.MedicineApiItemDto;
import dev.mps.domain.medicine.dto.MedicineApiResDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicineService implements ApplicationRunner {

    private final MedicineApiClient medicineApiClient;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    private static final int PAGE_SIZE = 100;

    @Override
    public void run(ApplicationArguments args) {

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM medicine",
                Integer.class
        );

        if (count != null && count > 0) {
            log.info("의약품 데이터가 이미 존재합니다. 초기 적재를 건너뜁니다. ({}건)", count);
            return;
        }

        log.info("의약품 데이터 초기 적재를 시작합니다.");

        int pageNo = 1;
        int totalCount = 0;

        while (true) {
            MedicineApiResDto response =
                    medicineApiClient.fetch(pageNo, PAGE_SIZE);

            if (response == null || response.body() == null) {
                log.warn("API 응답이 비정상적입니다. 적재를 중단합니다. page={}", pageNo);
                break;
            }

            List<MedicineApiItemDto> items = response.body().items();

            if (items == null || items.isEmpty()) {
                break;
            }

            batchInsert(items);
            totalCount += items.size();

            log.debug("page {} 적재 완료 (누적 {}건)", pageNo, totalCount);
            pageNo++;
        }
    }

    private void batchInsert(List<MedicineApiItemDto> items) {

        String sql = """
                    INSERT IGNORE INTO medicine
                    (item_seq, item_name, entp_name, information)
                    VALUES (?, ?, ?, ?)
                """;

        jdbcTemplate.batchUpdate(
                sql,
                items,
                100,
                (ps, item) -> {
                    ps.setString(1, item.itemSeq());
                    ps.setString(2, item.itemName());
                    ps.setString(3, item.entpName());
                    ps.setString(4, createInformationJson(item));
                }
        );
    }

    private String createInformationJson(MedicineApiItemDto item) {
        try {
            Map<String, Object> info = new HashMap<>();
            info.put("efcyQesitm", item.efcyQesitm());
            info.put("useMethodQesitm", item.useMethodQesitm());
            info.put("atpnWarnQesitm", item.atpnWarnQesitm());
            info.put("atpnQesitm", item.atpnQesitm());
            info.put("intrcQesitm", item.intrcQesitm());
            info.put("seQesitm", item.seQesitm());
            info.put("depositMethodQesitm", item.depositMethodQesitm());

            return objectMapper.writeValueAsString(info);

        } catch (JsonProcessingException e) {
            throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}

