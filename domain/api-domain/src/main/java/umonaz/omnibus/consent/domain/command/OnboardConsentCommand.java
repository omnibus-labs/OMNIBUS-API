package umonaz.omnibus.consent.domain.command;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import umonaz.omnibus.consent.domain.model.constant.ConsentType;
import umonaz.omnibus.consent.domain.model.entity.ConsentContext;
import umonaz.omnibus.consent.domain.model.entity.UserConsentHistory;

/**
 * 회원가입(onboard) 시점의 동의 묶음.
 *
 * <p>필수 2종은 반드시 true 여야 하고, 선택 2종은 값 자체가 있어야 한다(동의 여부와 무관하게 "선택했다"는 사실을 증적으로 남기기 위함).
 */
@Builder
public record OnboardConsentCommand(
        Boolean termsAccepted,
        Boolean privacyAccepted,
        String termsVersion,
        String privacyVersion,
        Boolean marketingConsent,
        Boolean adConsent,
        ConsentContext context) {

    public OnboardConsentCommand {
        if (context == null) {
            context = ConsentContext.empty();
        }
    }

    public boolean hasRequiredConsents() {
        return Boolean.TRUE.equals(termsAccepted)
                && Boolean.TRUE.equals(privacyAccepted)
                && isPresent(termsVersion)
                && isPresent(privacyVersion)
                && marketingConsent != null
                && adConsent != null;
    }

    /** 필수 2종 + 선택 2종 = 항상 4건의 이력을 만든다. */
    public List<UserConsentHistory> toHistories(final UUID userId) {
        final List<UserConsentHistory> histories = new ArrayList<>();
        histories.add(UserConsentHistory.of(userId, ConsentType.TERMS, termsAccepted, termsVersion, context));
        histories.add(UserConsentHistory.of(userId, ConsentType.PRIVACY, privacyAccepted, privacyVersion, context));
        histories.add(UserConsentHistory.of(userId, ConsentType.MARKETING, marketingConsent, null, context));
        histories.add(UserConsentHistory.of(userId, ConsentType.AD, adConsent, null, context));
        return histories;
    }

    private static boolean isPresent(final String value) {
        return value != null && !value.isBlank();
    }
}
