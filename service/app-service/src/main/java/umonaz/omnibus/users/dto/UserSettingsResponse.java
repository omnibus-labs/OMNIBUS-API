package umonaz.omnibus.users.dto;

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

    @Schema(description = "연락처(휴대폰 번호) 검색 허용 여부", example = "false")
    private final Boolean allowPhoneSearch;

    @Schema(description = "마케팅 정보 활용 동의", example = "false")
    private final Boolean marketingConsent;

    @Schema(description = "광고 수신 동의", example = "false")
    private final Boolean adConsent;

    @Schema(description = "비인연 사용자의 부고 수신 여부", example = "false")
    private final Boolean receiveNonRelationObituary;

    @Schema(
            description = "앱 진입(로그인·세션 복구) 시 잠금 해제 요구 여부. 비밀번호 변경·MY ROOM 비밀 설정 같은 민감 작업의 잠금 해제 검증과는 무관하다.",
            example = "true")
    private final Boolean requireAppLockOnLaunch;

    @Schema(description = "알림 10종 설정")
    private final NotificationSettingResponse notificationSettings;

    @Schema(description = "사용 중인 저장 용량 (byte). 업로드한 자산의 합계다.", example = "367001600")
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
                .requireAppLockOnLaunch(setting.getRequireAppLockOnLaunch())
                .notificationSettings(NotificationSettingResponse.of(setting.getNotificationSetting()))
                .usedStorage(Objects.requireNonNullElse(user.getUsedStorage(), 0L))
                .totalStorage(user.totalStorageOrDefault())
                .build();
    }
}
