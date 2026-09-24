package umonaz.omnibus.api.ad.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;

/**
 * 전단지 삭제 결과.
 *
 * <p>서버가 이력으로 남긴 값을 그대로 되돌려 준다. 클라이언트가 다시 쓰지는 않지만, 「누가 누구의 문에서
 * 무엇을 언제 지웠는지」가 응답에 드러나야 보상형 광고 정산 문의가 들어올 때 앱 로그만으로 대조할 수 있다.
 */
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
