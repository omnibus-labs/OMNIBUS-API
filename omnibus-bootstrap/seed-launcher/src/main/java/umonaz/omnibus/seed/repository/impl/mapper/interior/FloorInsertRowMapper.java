package umonaz.omnibus.seed.repository.impl.mapper.interior;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.ByteBuffer;
import java.sql.Timestamp;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;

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

    private final String floorType;

    private final String pattern;

    private final Double aspectRatio;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static FloorInsertRowMapper convert(Floor source, ObjectMapper objectMapper) throws JsonProcessingException {
        return FloorInsertRowMapper.builder()
                .id(convertBytes(UUID.randomUUID()))
                .name(source.getName())
                .imageId(convertBytes(source.getImage().getId()))
                .isPaid(source.getIsPaid())
                .price(source.getPrice())
                .floorType(
                        source.getFloorType() == null
                                ? null
                                : source.getFloorType().name())
                .pattern(objectMapper.writeValueAsString(source.getPattern()))
                .aspectRatio(source.getAspectRatio())
                .createdAt(source.getCreatedAt())
                .updatedAt(source.getUpdatedAt())
                .build();
    }

    private static byte[] convertBytes(UUID uuid) {
        return ByteBuffer.wrap(new byte[16])
                .putLong(uuid.getMostSignificantBits())
                .putLong(uuid.getLeastSignificantBits())
                .array();
    }
}
