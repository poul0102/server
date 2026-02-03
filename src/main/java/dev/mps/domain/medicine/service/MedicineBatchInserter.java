package dev.mps.domain.medicine.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.medicine.dto.MedicineApiItemDto;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class MedicineBatchInserter {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public int count() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM medicine", Integer.class
        );
    }

    public void insert(List<MedicineApiItemDto> items) {
        String sql = """
                INSERT IGNORE INTO medicine
                (item_seq, item_name, entp_name, information)
                VALUES (?, ?, ?, ?)
                """;

        jdbcTemplate.batchUpdate(sql, items, 100, (ps, item) -> {
            ps.setString(1, item.itemSeq());
            ps.setString(2, item.itemName());
            ps.setString(3, item.entpName());
            ps.setString(4, createInformationJson(item));
        });
    }

    private String createInformationJson(MedicineApiItemDto item) {
        try {
            Map<String, Object> info = new HashMap<>();
            info.put("efcyQesitm", item.efcyQesitm());
            info.put("useMethodQesitm",  item.useMethodQesitm());
            info.put("atpnWarnQesitm", item.atpnWarnQesitm());
            info.put("atpnQesitm",  item.atpnQesitm());
            info.put("intrcQesitm", item.intrcQesitm());
            info.put("seQesitm", item.seQesitm());
            info.put("depositMethodQesitm", item.depositMethodQesitm());

            return objectMapper.writeValueAsString(info);
        } catch (JsonProcessingException e) {
            throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}
