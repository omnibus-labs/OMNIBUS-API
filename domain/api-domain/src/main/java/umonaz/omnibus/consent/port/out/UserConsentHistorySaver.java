package umonaz.omnibus.consent.port.out;

import java.util.List;
import umonaz.omnibus.consent.domain.model.entity.UserConsentHistory;

public interface UserConsentHistorySaver {

    public List<UserConsentHistory> execute(final List<UserConsentHistory> histories);
}
