package umonaz.omnibus.api.users.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.Setting;

@Getter
@RequiredArgsConstructor
@Builder
public final class UserSettingsResponse {

    /**
     * 저장 용량 기본값 500MB.
     *
     * <p>저장 용량 정산 기능이 아직 없어 users.total_storage / used_storage 가 비어 있다. 앱이 게이지를 그릴 수 있도록 값이 없으면 이 기본값으로
     * 응답한다.
     */
    private static final long DEFAULT_TOTAL_STORAGE = 524_288_000L;

    @Schema(description = "연락처(휴대폰 번호) 검색 허용 여부", example = "false")
    private final Boolean allowPhoneSearch;

    @Schema(description = "마케팅 정보 활용 동의", example = "false")
    private final Boolean marketingConsent;

    @Schema(description = "광고 수신 동의", example = "false")
    private final Boolean adConsent;

    @Schema(description = "비인연 사용자의 부고 수신 여부", example = "false")
    private final Boolean receiveNonRelationObituary;

    @Schema(description = "알림 8종 설정")
    private final NotificationSettingResponse notificationSettings;

    @Schema(description = "사용 중인 저장 용량 (byte)", example = "0")
    private final Long usedStorage;

    @Schema(description = "전체 저장 용량 (byte)", example = "524288000")
    private final Long totalStorage;

    public static UserSettingsResponse of(final Users user) {
        final Setting setting = user.requireSetting();
        return UserSettingsResponse.builder()
                .allowPhoneSearch(setting.getAllowPhoneSearch())
                .marketingConsent(setting.getMarketingConsent())
                .adConsent(setting.getAdConsent())
                .receiveNonRelationObituary(setting.getReceiveNonRelationObituary())
                .notificationSettings(NotificationSettingResponse.of(setting.getNotificationSetting()))
                .usedStorage(Objects.requireNonNullElse(user.getUsedStorage(), 0L))
                .totalStorage(Objects.requireNonNullElse(user.getTotalStroage(), DEFAULT_TOTAL_STORAGE))
                .build();
    }
}
