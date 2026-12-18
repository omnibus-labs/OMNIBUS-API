package umonaz.omnibus.seed.repository;

import java.util.List;
import java.util.Objects;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSourceUtils;

public final class SeedBatchInsert {

    private SeedBatchInsert() {}

    public static int execute(
            final NamedParameterJdbcTemplate jdbcTemplate, final String table, final String query, final List<?> rows) {

        if (Objects.isNull(rows) || rows.isEmpty()) {
            return 0;
        }

        long before = count(jdbcTemplate, table);
        jdbcTemplate.batchUpdate(query, SqlParameterSourceUtils.createBatch(rows));

        return (int) (count(jdbcTemplate, table) - before);
    }

    private static long count(final NamedParameterJdbcTemplate jdbcTemplate, final String table) {
        Long count = jdbcTemplate.getJdbcTemplate().queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return Objects.isNull(count) ? 0L : count;
    }
}
