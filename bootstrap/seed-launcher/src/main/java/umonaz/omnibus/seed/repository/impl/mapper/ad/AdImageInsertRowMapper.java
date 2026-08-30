package umonaz.omnibus.seed.repository.impl.mapper.ad;

import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.util.UuidToBytesConverter;

/**
 * AdInsertQuery 기준으로 생성
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class AdImageInsertRowMapper implements AbstractInsertRowMapper {

    private final byte[] id;

    private final byte[] campaignId;

    private final byte[] imageId;

    private final String linkUrl;

    private final Integer weight;

    private final Boolean active;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static List<AdImageInsertRowMapper> convert(final List<AdImage> adImages) {
        return adImages.stream().map(AdImageInsertRowMapper::convert).toList();
    }

    public static AdImageInsertRowMapper convert(final AdImage adImage) {
        return AdImageInsertRowMapper.builder()
                .id(UuidToBytesConverter.generate(adImage.getId()))
                .campaignId(
                        Objects.isNull(adImage.getCampaign())
                                ? null
                                : UuidToBytesConverter.generate(
                                        adImage.getCampaign().getId()))
                .imageId(UuidToBytesConverter.generate(adImage.getImage().getId()))
                .linkUrl(adImage.getLinkUrl())
                .weight(adImage.getWeight())
                .active(adImage.getActive())
                .createdAt(new Timestamp(System.currentTimeMillis()))
                .updatedAt(new Timestamp(System.currentTimeMillis()))
                .build();
    }
}
