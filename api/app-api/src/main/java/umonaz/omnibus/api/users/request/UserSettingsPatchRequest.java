package umonaz.omnibus.api.users.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import java.util.Objects;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.consent.domain.model.entity.ConsentContext;
import umonaz.omnibus.users.domain.command.UserSettingsPatchCommand;

/**
 * 사용자 설정 부분 수정.
 *
 * <p>전달한 필드만 반영된다. 저장소의 다른 PATCH 와 동일하게 null 은 "요청에 없음 = 기존 값 유지" 로 해석하며 명시적 null 과 미전송을 구분하지 않는다.
 */
public record UserSettingsPatchRequest(
        @Schema(description = "연락처(휴대폰 번호) 검색 허용 여부", example = "true") Boolean allowPhoneSearch,
        @Schema(description = "마케팅 정보 활용 동의. 값이 바뀌면 동의 이력이 기록된다.", example = "false") Boolean marketingConsent,
        @Schema(description = "광고 수신 동의. 값이 바뀌면 동의 이력이 기록된다.", example = "true") Boolean adConsent,
        @Schema(description = "비인연 사용자의 부고 수신 여부", example = "false") Boolean receiveNonRelationObituary,
        @Schema(description = "알림 10종 부분 수정") @JsonProperty("notificationSettings")
                NotificationSettingRequest notificationSettings) {

    @JsonIgnore
    @AssertTrue(message = "수정할 설정을 하나 이상 포함해야 합니다.", groups = Patch.class)
    public boolean isAtLeastOneFieldPresent() {
        return !toCommand(null).isEmpty();
    }

    public UserSettingsPatchCommand toCommand(final ConsentContext context) {
        return UserSettingsPatchCommand.builder()
                .allowPhoneSearch(allowPhoneSearch)
                .marketingConsent(marketingConsent)
                .adConsent(adConsent)
                .receiveNonRelationObituary(receiveNonRelationObituary)
                .notificationSetting(Objects.isNull(notificationSettings) ? null : notificationSettings.toParam())
                .context(context)
                .build();
    }
}
