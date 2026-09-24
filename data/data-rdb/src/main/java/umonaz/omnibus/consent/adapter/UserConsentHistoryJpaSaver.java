package umonaz.omnibus.consent.adapter;

import java.util.List;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.consent.domain.model.entity.UserConsentHistory;
import umonaz.omnibus.consent.port.out.UserConsentHistorySaver;
import umonaz.omnibus.consent.repository.UserConsentHistoryRepository;
import umonaz.omnibus.data.annotation.Saver;

@Saver
@RequiredArgsConstructor
public class UserConsentHistoryJpaSaver implements UserConsentHistorySaver {

    private final UserConsentHistoryRepository userConsentHistoryRepository;

    @Override
    public List<UserConsentHistory> execute(final List<UserConsentHistory> histories) {
        return userConsentHistoryRepository.saveAll(histories);
    }
}
