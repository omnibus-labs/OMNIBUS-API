package umonaz.omnibus.seed.repository.impl.mapper.interior;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.util.UuidToBytesConverter;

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

    private final Integer displayOrder;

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
                .id(UuidToBytesConverter.generate(source.getId()))
                .name(source.getName())
                .imageId(UuidToBytesConverter.generate(source.getImage().getId()))
                .isPaid(source.getIsPaid())
                .price(source.getPrice())
                .displayOrder(source.getDisplayOrder())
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
}
