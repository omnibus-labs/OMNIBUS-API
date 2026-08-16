package umonaz.omnibus.api.users.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.consent.domain.command.OnboardConsentCommand;
import umonaz.omnibus.consent.domain.model.entity.ConsentContext;

/**
 * 회원가입 화면에서 체크한 4가지 동의.
 *
 * <p>필수 2종은 true 여야 하고 대응 문서 버전이 함께 와야 한다. 선택 2종은 값 자체가 필수다 — 사용자가 "선택했다"는 사실을 증적으로 남기기 위해 미전송(null) 을
 * 허용하지 않는다.
 */
public record OnboardRequest(
        @Schema(description = "이용약관 동의 (필수, true 여야 함)", example = "true")
                @NotNull(message = "이용약관 동의 여부는 필수입니다.", groups = Create.class) Boolean termsAccepted,
        @Schema(description = "개인정보 수집·이용 동의 (필수, true 여야 함)", example = "true")
                @NotNull(message = "개인정보 수집·이용 동의 여부는 필수입니다.", groups = Create.class) Boolean privacyAccepted,
        @Schema(description = "동의한 이용약관 버전 (시행일 YYYY-MM-DD)", example = "2026-09-02")
                @Size(max = 255, message = "약관 버전은 255자 이하여야 합니다.", groups = Create.class)
                String termsVersion,
        @Schema(description = "동의한 개인정보처리방침 버전 (시행일 YYYY-MM-DD)", example = "2026-09-02")
                @Size(max = 255, message = "개인정보처리방침 버전은 255자 이하여야 합니다.", groups = Create.class)
                String privacyVersion,
        @Schema(description = "마케팅 정보 활용 동의 (선택이지만 값은 필수)", example = "false")
                @NotNull(message = "마케팅 정보 활용 동의 여부는 필수입니다.", groups = Create.class) Boolean marketingConsent,
        @Schema(description = "광고 수신 동의 (선택이지만 값은 필수)", example = "false")
                @NotNull(message = "광고 수신 동의 여부는 필수입니다.", groups = Create.class) Boolean adConsent) {

    @JsonIgnore
    @AssertTrue(message = "이용약관에 동의해야 가입할 수 있습니다.", groups = Create.class)
    public boolean isTermsAccepted() {
        return Boolean.TRUE.equals(termsAccepted);
    }

    @JsonIgnore
    @AssertTrue(message = "개인정보 수집·이용에 동의해야 가입할 수 있습니다.", groups = Create.class)
    public boolean isPrivacyAccepted() {
        return Boolean.TRUE.equals(privacyAccepted);
    }

    @JsonIgnore
    @AssertTrue(message = "동의한 이용약관 버전을 함께 보내야 합니다.", groups = Create.class)
    public boolean isTermsVersionPresent() {
        return termsVersion != null && !termsVersion.isBlank();
    }

    @JsonIgnore
    @AssertTrue(message = "동의한 개인정보처리방침 버전을 함께 보내야 합니다.", groups = Create.class)
    public boolean isPrivacyVersionPresent() {
        return privacyVersion != null && !privacyVersion.isBlank();
    }

    public OnboardConsentCommand toCommand(final ConsentContext context) {
        return OnboardConsentCommand.builder()
                .termsAccepted(termsAccepted)
                .privacyAccepted(privacyAccepted)
                .termsVersion(termsVersion == null ? null : termsVersion.strip())
                .privacyVersion(privacyVersion == null ? null : privacyVersion.strip())
                .marketingConsent(marketingConsent)
                .adConsent(adConsent)
                .context(context)
                .build();
    }
}
