package umonaz.omnibus.seed.repository.impl.mapper.variant;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.decoration.domain.model.vo.HandleVariant;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.util.UuidToBytesConverter;

@Getter
@RequiredArgsConstructor
@Builder
public final class HandleVariantInsertRowMapper implements AbstractInsertRowMapper {

    private final byte[] handleId;

    private final byte[] imageId;

    private final String slot;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static List<HandleVariantInsertRowMapper> convert(
            final byte[] handleId, final Collection<HandleVariant> source) {
        Timestamp now = Timestamp.from(Instant.now());

        return source.stream()
                .map(handleVariant -> HandleVariantInsertRowMapper.builder()
                        .handleId(handleId)
                        .imageId(UuidToBytesConverter.generate(
                                handleVariant.getImage().getId()))
                        .slot(handleVariant.getSlot())
                        .createdAt(now)
                        .updatedAt(now)
                        .build())
                .toList();
    }
}
