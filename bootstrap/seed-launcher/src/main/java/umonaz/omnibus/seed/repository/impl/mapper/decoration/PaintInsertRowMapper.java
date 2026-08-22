package umonaz.omnibus.seed.repository.impl.mapper.decoration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.util.UuidToBytesConverter;

/**
 *  DoorDecorationInsertQuery 기준으로 생성
 */
@Builder
@RequiredArgsConstructor
@Getter
public final class PaintInsertRowMapper implements AbstractInsertRowMapper {

    private final byte[] id;

    private final String name;

    private final byte[] imageId;

    private final Boolean isPaid;

    private final Integer price;

    private final String handleColorName;

    private final Double paintAspectRatio;

    private final Double beginX;

    private final Double beginY;

    private final Double endX;

    private final Double endY;

    private final String stops;

    private final String colors;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static PaintInsertRowMapper convert(Paint source, ObjectMapper objectMapper) throws JsonProcessingException {

        return PaintInsertRowMapper.builder()
                .id(UuidToBytesConverter.generate(source.getId()))
                .name(source.getName())
                .imageId(UuidToBytesConverter.generate(source.getImage().getId()))
                .isPaid(source.getIsPaid())
                .price(source.getPrice())
                .handleColorName(source.getHandleColorName())
                .paintAspectRatio(source.getPaintAspectRatio())
                .beginX(source.getGradient().getBegin().getDx())
                .beginY(source.getGradient().getBegin().getDy())
                .endX(source.getGradient().getEnd().getDx())
                .endY(source.getGradient().getEnd().getDy())
                .stops(objectMapper.writeValueAsString(source.getGradient().getStops()))
                .colors(objectMapper.writeValueAsString(source.getGradient().getColors()))
                .createdAt(source.getCreatedAt())
                .updatedAt(source.getUpdatedAt())
                .build();
    }
}
