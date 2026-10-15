package umonaz.omnibus.seed.repository.impl.mapper.decoration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.util.UuidToBytesConverter;

/**
 *  DoorDecorationInsertQuery 기준으로 생성
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class HandleInsertRowMapper implements AbstractInsertRowMapper {
    private final byte[] id;

    private final String name;

    private final byte[] imageId;

    private final Boolean isPaid;

    private final Integer price;

    private final Double handleDx;

    private final Double handleDy;

    private final String size;

    private final String uiProperties;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static HandleInsertRowMapper convert(final Handle source, final ObjectMapper objectMapper)
            throws JsonProcessingException {
        return HandleInsertRowMapper.builder()
                .id(UuidToBytesConverter.generate(source.getId()))
                .name(source.getName())
                .imageId(UuidToBytesConverter.generate(source.getImage().getId()))
                .isPaid(source.getIsPaid())
                .price(source.getPrice())
                .handleDx(source.getPosition().getDx())
                .handleDy(source.getPosition().getDy())
                .size(objectMapper.writeValueAsString(source.getSize()))
                .uiProperties(objectMapper.writeValueAsString(source.getUiProperties()))
                .createdAt(new Timestamp(System.currentTimeMillis()))
                .updatedAt(new Timestamp(System.currentTimeMillis()))
                .build();
    }
}
