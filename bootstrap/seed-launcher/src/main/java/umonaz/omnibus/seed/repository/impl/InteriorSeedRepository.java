package umonaz.omnibus.seed.repository.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.interior.rdb.entity.variant.InteriorVariant;
import umonaz.omnibus.seed.common.SeedException;
import umonaz.omnibus.seed.common.constant.query.InteriorInsertQuery;
import umonaz.omnibus.seed.repository.SeedBatchInsert;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.interior.FloorInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.interior.InteriorVariantInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.interior.InteriorVariantOptionInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.interior.PropInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.interior.WallInsertRowMapper;

@Repository
@RequiredArgsConstructor
public class InteriorSeedRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private final ObjectMapper objectMapper;

    /**
     * @return 쿼리별 새로 들어간 행 수
     */
    public Map<InteriorInsertQuery, Integer> saveAll(final List<Interior> interiors) {
        Map<InteriorInsertQuery, List<AbstractInsertRowMapper>> rows = emptyRows();

        for (Interior interior : interiors) {
            switch (interior) {
                case Wall wall -> rows.get(InteriorInsertQuery.WALL_QUERY).add(toRow(wall));

                case Floor floor -> rows.get(InteriorInsertQuery.FLOOR_QUERY).add(toRow(floor));

                case Prop prop -> addProp(prop, rows);

                default ->
                    throw new SeedException(
                            "저장할 줄 모르는 인테리어입니다: " + interior.getClass().getSimpleName());
            }
        }

        return bulkInsert(rows);
    }

    /** 소품은 변형과 옵션을 함께 만든다. 변형이 먼저 들어가야 소품의 외래키가 걸리지 않는다. */
    private void addProp(final Prop prop, final Map<InteriorInsertQuery, List<AbstractInsertRowMapper>> rows) {
        InteriorVariant variant = prop.getVariant();
        byte[] variantId = null;

        if (Objects.nonNull(variant)) {
            InteriorVariantInsertRowMapper variantRow = InteriorVariantInsertRowMapper.convert(variant);
            rows.get(InteriorInsertQuery.INTERIOR_VARIANT_QUERY).add(variantRow);
            variantId = variantRow.getId();

            byte[] boundVariantId = variantId;
            variant.getOptions().forEach(option -> rows.get(InteriorInsertQuery.INTERIOR_VARIANT_OPTION_QUERY)
                    .add(InteriorVariantOptionInsertRowMapper.convert(boundVariantId, option)));
        }

        rows.get(InteriorInsertQuery.PROP_QUERY).add(toRow(variantId, prop));
    }

    /** 선언 순서대로 넣는다. interior_variant -> prop -> option 순서를 지켜야 외래키가 걸리지 않는다. */
    private static Map<InteriorInsertQuery, List<AbstractInsertRowMapper>> emptyRows() {
        Map<InteriorInsertQuery, List<AbstractInsertRowMapper>> rows = new EnumMap<>(InteriorInsertQuery.class);

        for (InteriorInsertQuery query : InteriorInsertQuery.values()) {
            rows.put(query, new ArrayList<>());
        }

        return rows;
    }

    private Map<InteriorInsertQuery, Integer> bulkInsert(
            final Map<InteriorInsertQuery, List<AbstractInsertRowMapper>> rows) {

        Map<InteriorInsertQuery, Integer> inserted = new EnumMap<>(InteriorInsertQuery.class);

        rows.forEach((query, batch) ->
                inserted.put(query, SeedBatchInsert.execute(jdbcTemplate, query.getTable(), query.getQuery(), batch)));

        return inserted;
    }

    private WallInsertRowMapper toRow(final Wall wall) {
        try {
            return WallInsertRowMapper.convert(wall, objectMapper);
        } catch (JsonProcessingException e) {
            throw new SeedException("방벽 직렬화에 실패했습니다: " + wall.getName(), e);
        }
    }

    private FloorInsertRowMapper toRow(final Floor floor) {
        try {
            return FloorInsertRowMapper.convert(floor, objectMapper);
        } catch (JsonProcessingException e) {
            throw new SeedException("방바닥 직렬화에 실패했습니다: " + floor.getName(), e);
        }
    }

    private PropInsertRowMapper toRow(final byte[] variantId, final Prop prop) {
        try {
            return PropInsertRowMapper.convert(variantId, objectMapper, prop);
        } catch (JsonProcessingException e) {
            throw new SeedException("소품 직렬화에 실패했습니다: " + prop.getName(), e);
        }
    }
}
