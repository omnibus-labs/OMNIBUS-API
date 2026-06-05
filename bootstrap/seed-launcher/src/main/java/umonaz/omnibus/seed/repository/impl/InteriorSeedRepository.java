package umonaz.omnibus.seed.repository.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSourceUtils;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.interior.rdb.entity.variant.InteriorVariant;
import umonaz.omnibus.interior.rdb.entity.variant.Option;
import umonaz.omnibus.seed.common.constant.progress.ProgressBarColorCode;
import umonaz.omnibus.seed.common.constant.query.InteriorInsertQuery;
import umonaz.omnibus.seed.repository.ResourceSeedRepository;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.interior.*;
import umonaz.omnibus.seed.util.ProgressBarProvider;
import umonaz.omnibus.seed.util.ProgressBarStyleProvider;

@Repository
@RequiredArgsConstructor
public class InteriorSeedRepository implements ResourceSeedRepository<Interior> {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private final ObjectMapper objectMapper;

    @Getter
    @RequiredArgsConstructor(access = AccessLevel.PACKAGE)
    private enum InteriorType {
        PROP(Prop.class.getSimpleName(), Prop.class),
        INTERIOR_VARIANT(InteriorVariant.class.getSimpleName(), InteriorVariant.class),
        OPTION(Option.class.getSimpleName(), Option.class),
        WALL(Wall.class.getSimpleName(), Wall.class),
        FLOOR(Floor.class.getSimpleName(), Floor.class);

        private final String typeName;
        private final Class<?> typeClass;

        static InteriorType of(Class<?> clazz) {
            return Stream.of(values())
                    .filter(interiorType -> interiorType.getTypeClass().equals(clazz))
                    .findAny()
                    .orElse(null);
        }
    }

    @Override
    public boolean saveAll(Iterable<Interior> entities) {

        // 순서 보장
        Map<InteriorType, List<AbstractInsertRowMapper>> insertRowMappers =
                new LinkedHashMap<InteriorType, List<AbstractInsertRowMapper>>() {
                    {
                        // INTERIOR_VARIANT 먼저 Insert
                        put(InteriorType.INTERIOR_VARIANT, new ArrayList<AbstractInsertRowMapper>());
                        put(InteriorType.PROP, new ArrayList<AbstractInsertRowMapper>());
                        put(InteriorType.OPTION, new ArrayList<AbstractInsertRowMapper>());

                        put(InteriorType.WALL, new ArrayList<AbstractInsertRowMapper>());
                        put(InteriorType.FLOOR, new ArrayList<AbstractInsertRowMapper>());
                    }
                };

        for (Interior interior : entities) {
            switch (interior) {
                case Wall wall -> {
                    try {
                        insertRowMappers
                                .get(InteriorType.of(Wall.class))
                                .add(WallInsertRowMapper.convert(wall, objectMapper));
                    } catch (JsonProcessingException e) {
                        e.printStackTrace();
                    }
                }

                case Floor floor -> {
                    try {
                        insertRowMappers
                                .get(InteriorType.of(Floor.class))
                                .add(FloorInsertRowMapper.convert(floor, objectMapper));
                    } catch (JsonProcessingException e) {
                        e.printStackTrace();
                    }
                }
                case Prop prop -> generateProp(prop, insertRowMappers);
                default -> {}
            }
        }

        bulkInsert(insertRowMappers);

        return true;
    }

    private void generateProp(Prop prop, Map<InteriorType, List<AbstractInsertRowMapper>> insertRowMappers) {
        InteriorVariant interiorVariant = prop.getVariant();
        byte[] variantId = null;

        if (Objects.nonNull(interiorVariant)) {
            // InteriorVariant를 먼저 저장 후 Prop 저장
            InteriorVariantInsertRowMapper variantInsertRowMapper =
                    InteriorVariantInsertRowMapper.convert(interiorVariant);
            insertRowMappers.get(InteriorType.INTERIOR_VARIANT).add(variantInsertRowMapper);
            variantId = variantInsertRowMapper.getId();

            // Option들도 함께 저장
            interiorVariant.getOptions().forEach(option -> {
                insertRowMappers
                        .get(InteriorType.OPTION)
                        .add(InteriorVariantOptionInsertRowMapper.convert(variantInsertRowMapper.getId(), option));
            });
        }

        try {
            PropInsertRowMapper propInsertRowMapper = PropInsertRowMapper.convert(variantId, objectMapper, prop);
            insertRowMappers.get(InteriorType.PROP).add(propInsertRowMapper);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    private void bulkInsert(Map<InteriorType, List<AbstractInsertRowMapper>> map) {
        ProgressBarProvider progressBarProvider = ProgressBarProvider.of(
                "데이터베이스 반영 (INTERIOR DOMAIN)", ProgressBarStyleProvider.commonStyle(ProgressBarColorCode.CYAN));

        progressBarProvider.execute(map.entrySet(), (entry) -> {
            final String query =
                    switch (entry.getKey()) {
                        // Variant 먼저 Insert
                        case INTERIOR_VARIANT:
                            yield InteriorInsertQuery.INTERIOR_VARIANT_QUERY.getQuery();

                        case PROP:
                            yield InteriorInsertQuery.PROP_QUERY.getQuery();

                        case OPTION:
                            yield InteriorInsertQuery.INTERIOR_VARIANT_OPTION_QUERY.getQuery();

                        case WALL:
                            yield InteriorInsertQuery.WALL_QUERY.getQuery();

                        case FLOOR:
                            yield InteriorInsertQuery.FLOOR_QUERY.getQuery();

                        default:
                            yield null;
                    };

            if (Objects.nonNull(query)) {
                SqlParameterSource[] sqlParameters = SqlParameterSourceUtils.createBatch(entry.getValue());
                jdbcTemplate.batchUpdate(query, sqlParameters);
            }
        });
    }
}
