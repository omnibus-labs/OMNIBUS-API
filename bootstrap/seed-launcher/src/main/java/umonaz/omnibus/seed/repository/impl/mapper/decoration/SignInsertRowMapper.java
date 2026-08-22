package umonaz.omnibus.seed.repository.impl.mapper.decoration;

import java.sql.Timestamp;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.util.UuidToBytesConverter;

/**
 *  DoorDecorationInsertQuery 기준으로 생성
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class SignInsertRowMapper implements AbstractInsertRowMapper {

    private final byte[] id;

    private final String name;

    private final byte[] imageId;

    private final Boolean isPaid;

    private final Integer price;

    private final Double width;

    private final Double signDx;

    private final Double signDy;

    private final Double signAspectRatio;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static SignInsertRowMapper convert(final Sign sign) {
        return SignInsertRowMapper.builder()
                .id(UuidToBytesConverter.generate(sign.getId()))
                .name(sign.getName())
                .imageId(UuidToBytesConverter.generate(sign.getImage().getId()))
                .isPaid(sign.getIsPaid())
                .price(sign.getPrice())
                .width(sign.getWidth())
                .signDx(sign.getPosition().getDx())
                .signDy(sign.getPosition().getDy())
                .signAspectRatio(sign.getAspectRatio())
                .createdAt(new Timestamp(System.currentTimeMillis()))
                .updatedAt(new Timestamp(System.currentTimeMillis()))
                .build();
    }
}
