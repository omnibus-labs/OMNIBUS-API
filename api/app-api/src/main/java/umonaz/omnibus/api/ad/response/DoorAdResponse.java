package umonaz.omnibus.api.ad.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;

/**
 * 문에 붙어 있는 전단지 한 장. 문 조회 응답의 {@code ads[]} 원소다.
 */
@RequiredArgsConstructor
@Getter
@Builder
@Schema(description = "문에 붙어 있는 전단지")
public final class DoorAdResponse {

    @Schema(description = "전단지 인스턴스 ID. 삭제 API 에 그대로 넘긴다", example = "9f1d6c3e-1f2a-4c8b-9a0e-2b7d5f4c1a33")
    @JsonProperty("id")
    private final String doorAdId;

    @Schema(description = "광고 이미지 카탈로그 ID. 같은 값이 한 문에 여러 번 나올 수 있다")
    private final String adImageId;

    @Schema(description = "전단지 이미지 URL", example = "/uploads/ads/sample.png")
    private final String imageUrl;

    @Schema(description = "전단지를 눌렀을 때 열 링크. 없으면 null", nullable = true)
    private final String linkUrl;

    private final AdPositionResponse position;

    @Schema(description = "붙은 시각", example = "2026-08-18T08:00:00")
    private final LocalDateTime attachedAt;

    public static DoorAdResponse of(final DoorAd doorAd) {
        return DoorAdResponse.builder()
                .doorAdId(doorAd.getId().toString())
                .adImageId(doorAd.getAdImage().getId().toString())
                .imageUrl(doorAd.getAdImage().imageUrl())
                .linkUrl(doorAd.getAdImage().getLinkUrl())
                .position(AdPositionResponse.of(doorAd.getPosition()))
                .attachedAt(doorAd.getAttachedAt())
                .build();
    }
}
