package umonaz.omnibus.api.usercode.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.usercode.domain.model.UserCodePreview;

/** 미리보기 응답. suffix 는 항상 4자리 zero-padding 문자열이다. */
@Getter
@RequiredArgsConstructor
@Builder
public final class UserCodePreviewResponse {

    /** {@code {prefix}-{suffix}} 형태의 고유번호 */
    private final String userCode;

    /** 대문자로 정규화된 prefix */
    private final String prefix;

    /** 4자리 zero-padding suffix ("0001" ~ "9999") */
    private final String suffix;

    /** 확정 API 에 그대로 전달할 예약 ID */
    private final String holdId;

    /** 예약 만료 시각 (ISO 8601, offset 포함) */
    private final String holdExpiresAt;

    /** 해당 prefix 의 잔여 가용 개수. 확정된 번호만 센다 (예약 중인 번호는 제외하지 않음). */
    private final int remainingCount;

    public static UserCodePreviewResponse of(final UserCodePreview preview) {
        return UserCodePreviewResponse.builder()
                .userCode(preview.userCode().value())
                .prefix(preview.userCode().prefix())
                .suffix(preview.userCode().paddedSuffix())
                .holdId(preview.hold().holdId().toString())
                .holdExpiresAt(preview.hold().expiresAt().toString())
                .remainingCount(preview.remainingCount())
                .build();
    }
}
