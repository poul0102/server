package dev.mps.domain.pharmacy.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.pharmacy.dto.PharmacyApiItemDto;
import dev.mps.domain.pharmacy.dto.PharmacyApiRes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Types;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PharmacySaveService implements ApplicationRunner {

    private final PharmacyApiClient pharmacyApiClient;
    private final JdbcTemplate jdbcTemplate;

    private static final int PAGE_SIZE = 1000;

    @Override
    public void run(ApplicationArguments args) {

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM pharmacy",
                Integer.class
        );

        if (count != null && count > 0) {
            log.info("약국 데이터가 이미 존재합니다. 초기 적재를 건너뜁니다. ({}건)", count);
            return;
        }

        log.info("약국 데이터 초기 적재를 시작합니다.");

        int pageNo = 1;
        int totalCount = 0;

        while (true) {
            PharmacyApiRes response = pharmacyApiClient.fetch(pageNo, PAGE_SIZE);

            if (response == null || response.body() == null) {
                log.warn("API 응답이 비정상입니다. page={}", pageNo);
                break;
            }

            List<PharmacyApiItemDto> items = response.body().items();

            if (items == null || items.isEmpty()) {
                break;
            }

            batchInsert(items);
            totalCount += items.size();

            log.debug("page {} 적재 완료 (누적 {}건)", pageNo, totalCount);
            pageNo++;
        }

        log.info("약국 데이터 초기 적재 완료 (총 {}건)", totalCount);
    }

    private void batchInsert(List<PharmacyApiItemDto> items) {

        String sql = """
                    INSERT IGNORE INTO pharmacy
                    (ykiho, name, address, phone_number, x, y)
                    VALUES (?, ?, ?, ?, ?, ?)
                """;

        jdbcTemplate.batchUpdate(
                sql,
                items,
                500,
                (ps, item) -> {
                    ps.setString(1, item.ykiho());
                    ps.setString(2, item.name());
                    ps.setString(3, item.address());
                    ps.setString(4, item.phoneNumber());
                    setBigDecimal(ps, 5, item.x());
                    setBigDecimal(ps, 6, item.y());
                }
        );
    }

    private void setBigDecimal(PreparedStatement ps, int index, BigDecimal value) {
        try {
            if (value == null) ps.setNull(index, Types.DECIMAL);
            else ps.setBigDecimal(index, value);
        } catch (Exception e) {
            throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}
