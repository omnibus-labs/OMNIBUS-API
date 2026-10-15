package umonaz.omnibus.seed.repository.impl.mapper.interior;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.util.UuidToBytesConverter;

/**
 * InteriorInsertQuery 기준으로 생성
 */
@Builder
@RequiredArgsConstructor
@Getter
public final class FloorInsertRowMapper implements AbstractInsertRowMapper {

    private final byte[] id;

    private final String name;

    private final byte[] imageId;

    private final Boolean isPaid;

    private final Integer price;

    private final Integer displayOrder;

    private final String floorType;

    private final String pattern;

    private final Double aspectRatio;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static FloorInsertRowMapper convert(Floor source, ObjectMapper objectMapper) throws JsonProcessingException {
        return FloorInsertRowMapper.builder()
                .id(UuidToBytesConverter.generate(source.getId()))
                .name(source.getName())
                .imageId(UuidToBytesConverter.generate(source.getImage().getId()))
                .isPaid(source.getIsPaid())
                .price(source.getPrice())
                .displayOrder(source.getDisplayOrder())
                .floorType(
                        source.getFloorType() == null
                                ? null
                                : source.getFloorType().getType())
                .pattern(objectMapper.writeValueAsString(source.getPattern()))
                .aspectRatio(source.getAspectRatio())
                .createdAt(source.getCreatedAt())
                .updatedAt(source.getUpdatedAt())
                .build();
    }
}
