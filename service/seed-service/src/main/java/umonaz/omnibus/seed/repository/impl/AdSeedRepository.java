package umonaz.omnibus.seed.repository.impl;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.seed.common.constant.query.AdInsertQuery;
import umonaz.omnibus.seed.repository.SeedBatchInsert;
import umonaz.omnibus.seed.repository.impl.mapper.ad.AdImageInsertRowMapper;

@Repository
@RequiredArgsConstructor
public class AdSeedRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * @return 쿼리별 새로 들어간 행 수
     */
    public Map<AdInsertQuery, Integer> saveAll(final List<AdImage> adImages) {
        Map<AdInsertQuery, Integer> inserted = new EnumMap<>(AdInsertQuery.class);

        inserted.put(
                AdInsertQuery.AD_IMAGE_QUERY,
                SeedBatchInsert.execute(
                        jdbcTemplate,
                        AdInsertQuery.AD_IMAGE_QUERY.getTable(),
                        AdInsertQuery.AD_IMAGE_QUERY.getQuery(),
                        AdImageInsertRowMapper.convert(adImages)));

        return inserted;
    }
}
