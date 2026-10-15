package umonaz.omnibus.seed.repository;

import java.util.List;
import java.util.Objects;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSourceUtils;

/**
 * INSERT IGNORE 벌크 삽입과 그 결과 집계.
 *
 * <p>몇 건이 실제로 들어갔는지는 batchUpdate 의 반환값으로 알 수 없다. rewriteBatchedStatements 를 켜면 MySQL 이 행마다 SUCCESS_NO_INFO(-2)
 * 를 주기 때문이다. 그래서 앞뒤로 COUNT(*) 를 찍어 차이를 센다. 시드는 한 번에 수십~수백 건이라 이 정도 조회는 문제되지 않는다.
 */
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

    /** table 은 코드 안의 enum 상수에서만 온다. 외부 입력이 섞이지 않는다. */
    private static long count(final NamedParameterJdbcTemplate jdbcTemplate, final String table) {
        Long count = jdbcTemplate.getJdbcTemplate().queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return Objects.isNull(count) ? 0L : count;
    }
}
