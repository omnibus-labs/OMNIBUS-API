package umonaz.omnibus.seed.repository.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.seed.common.SeedException;
import umonaz.omnibus.seed.common.constant.query.DoorDecorationInsertQuery;
import umonaz.omnibus.seed.repository.SeedBatchInsert;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.decoration.HandleInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.decoration.PaintInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.decoration.SignInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.variant.HandleVariantInsertRowMapper;

@Repository
@RequiredArgsConstructor
public class DoorDecorationSeedRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private final ObjectMapper objectMapper;

    /**
     * @return 쿼리별 새로 들어간 행 수
     */
    public Map<DoorDecorationInsertQuery, Integer> saveAll(final List<DoorDecoration> decorations) {
        Map<DoorDecorationInsertQuery, List<AbstractInsertRowMapper>> rows = emptyRows();

        for (DoorDecoration decoration : decorations) {
            switch (decoration) {
                case Paint paint ->
                    rows.get(DoorDecorationInsertQuery.PAINT_QUERY).add(toRow(paint));

                case Handle handle -> {
                    HandleInsertRowMapper row = toRow(handle);
                    rows.get(DoorDecorationInsertQuery.HANDLE_QUERY).add(row);

                    // 손잡이 변형은 손잡이와 같은 배치에서 함께 넣는다.
                    rows.get(DoorDecorationInsertQuery.HANDLE_VARIANT_QUERY)
                            .addAll(HandleVariantInsertRowMapper.convert(row.getId(), handle.getVariants()));
                }

                case Sign sign -> rows.get(DoorDecorationInsertQuery.SIGN_QUERY).add(SignInsertRowMapper.convert(sign));

                default ->
                    throw new SeedException(
                            "저장할 줄 모르는 문 장식입니다: " + decoration.getClass().getSimpleName());
            }
        }

        return bulkInsert(rows);
    }

    /** 선언 순서대로 넣는다. 손잡이가 손잡이 변형보다 먼저 들어가야 외래키가 걸리지 않는다. */
    private static Map<DoorDecorationInsertQuery, List<AbstractInsertRowMapper>> emptyRows() {
        Map<DoorDecorationInsertQuery, List<AbstractInsertRowMapper>> rows =
                new EnumMap<>(DoorDecorationInsertQuery.class);

        for (DoorDecorationInsertQuery query : DoorDecorationInsertQuery.values()) {
            rows.put(query, new ArrayList<>());
        }

        return rows;
    }

    private Map<DoorDecorationInsertQuery, Integer> bulkInsert(
            final Map<DoorDecorationInsertQuery, List<AbstractInsertRowMapper>> rows) {

        Map<DoorDecorationInsertQuery, Integer> inserted = new EnumMap<>(DoorDecorationInsertQuery.class);

        rows.forEach((query, batch) ->
                inserted.put(query, SeedBatchInsert.execute(jdbcTemplate, query.getTable(), query.getQuery(), batch)));

        return inserted;
    }

    private PaintInsertRowMapper toRow(final Paint paint) {
        try {
            return PaintInsertRowMapper.convert(paint, objectMapper);
        } catch (JsonProcessingException e) {
            throw new SeedException("페인트 직렬화에 실패했습니다: " + paint.getName(), e);
        }
    }

    private HandleInsertRowMapper toRow(final Handle handle) {
        try {
            return HandleInsertRowMapper.convert(handle, objectMapper);
        } catch (JsonProcessingException e) {
            throw new SeedException("손잡이 직렬화에 실패했습니다: " + handle.getName(), e);
        }
    }
}
