package umonaz.omnibus.usercode.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.usercode.domain.model.UserCodePreview;

@Getter
@RequiredArgsConstructor
@Builder
public final class UserCodePreviewResponse {

    private final String userCode;

    /** 대문자로 정규화된 prefix */
    private final String prefix;

    /** 4자리 zero-padding suffix ("0001" ~ "9999") */
    private final String suffix;

    /** 확정 API 에 그대로 전달할 예약 ID */
    private final String holdId;

    private final String holdExpiresAt;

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
