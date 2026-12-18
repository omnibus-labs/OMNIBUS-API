package umonaz.omnibus.ad.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;

@RequiredArgsConstructor
@Getter
@Builder
@Schema(description = "전단지 삭제 결과")
public final class DoorAdDeleteResponse {

    @Schema(description = "지워진 전단지 ID")
    private final String adId;

    @Schema(description = "전단지가 붙어 있던 문 ID")
    private final String doorId;

    @Schema(description = "문 주인 사용자 ID")
    private final String doorOwnerUserId;

    @Schema(description = "지운 사용자 ID")
    private final String deletedByUserId;

    @Schema(description = "지운 시각", example = "2026-08-18T08:30:00")
    private final LocalDateTime deletedAt;

    public static DoorAdDeleteResponse of(final DoorAd doorAd) {
        return DoorAdDeleteResponse.builder()
                .adId(doorAd.getId().toString())
                .doorId(doorAd.getDoor().getId().toString())
                .doorOwnerUserId(doorAd.getDoorOwner().getId().toString())
                .deletedByUserId(doorAd.getDeletedBy().getId().toString())
                .deletedAt(doorAd.deletedAtValue())
                .build();
    }
}
