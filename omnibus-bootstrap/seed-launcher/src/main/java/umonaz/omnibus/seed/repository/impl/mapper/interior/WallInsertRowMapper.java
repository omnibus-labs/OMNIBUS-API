package umonaz.omnibus.seed.repository.impl.mapper.interior;


import java.nio.ByteBuffer;
import java.sql.Timestamp;
import java.util.UUID;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;

/**
 * InteriorInsertQuery 기준으로 생성
 */
@Builder
@RequiredArgsConstructor
@Getter
public final class WallInsertRowMapper implements AbstractInsertRowMapper {

    private final byte[] id;

    private final String name;

    private final byte[] imageId;

    private final Boolean isPaid;

    private final Integer price;

    private final Double aspectRatio;

    private final Double beginX;

    private final Double beginY;

    private final Double endX;

    private final Double endY;

    private final String stops;

    private final String colors;

    private final String uiProperties;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static WallInsertRowMapper convert(Wall source, ObjectMapper objectMapper) throws JsonProcessingException {
        return WallInsertRowMapper.builder()
                .id(convertBytes(UUID.randomUUID()))
                .name(source.getName())
                .imageId(convertBytes(source.getImage().getId()))
                .isPaid(source.getIsPaid())
                .price(source.getPrice())
                .aspectRatio(source.getAspectRatio())
                .beginX(source.getGradient().getBegin().getDx())
                .beginY(source.getGradient().getBegin().getDy())
                .endX(source.getGradient().getEnd().getDx())
                .endY(source.getGradient().getEnd().getDy())
                .stops(objectMapper.writeValueAsString(source.getGradient().getStops()))
                .colors(objectMapper.writeValueAsString(source.getGradient().getColors()))
                .uiProperties(objectMapper.writeValueAsString(source.getUiProperties()))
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
