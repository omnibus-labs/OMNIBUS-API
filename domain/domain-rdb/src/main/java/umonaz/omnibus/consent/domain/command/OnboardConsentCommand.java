package umonaz.omnibus.consent.domain.command;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import umonaz.omnibus.consent.domain.model.constant.ConsentType;
import umonaz.omnibus.consent.domain.model.entity.ConsentContext;
import umonaz.omnibus.consent.domain.model.entity.UserConsentHistory;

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
