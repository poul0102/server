package dev.mps.domain.pharmacy.service;

import dev.mps.domain.pharmacy.dto.PharmacyApiItemDto;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PharmacyBatchInserter {

    private final JdbcTemplate jdbcTemplate;

    public int count() {
        return jdbcTemplate.queryForObject(
                "select count(*) from pharmacy", Integer.class
        );
    }

    public void insert(List<PharmacyApiItemDto> items) {
        String sql = """
                INSERT IGNORE INTO pharmacy
                (ykiho, name, address, phone_number, x, y, location)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        jdbcTemplate.batchUpdate(sql, items, 500, (ps, item) -> {
            ps.setString(1, item.ykiho());
            ps.setString(2, item.name());
            ps.setString(3, item.address());
            ps.setString(4, item.phoneNumber());
            setBigDecimal(ps, 5, item.x());
            setBigDecimal(ps, 6, item.y());
            ps.setString(7, item.location());
        });
    }

    private void setBigDecimal(PreparedStatement ps, int index, BigDecimal value) throws SQLException {
        if (value == null) ps.setNull(index, Types.DECIMAL);
        else ps.setBigDecimal(index, value);
    }
}
