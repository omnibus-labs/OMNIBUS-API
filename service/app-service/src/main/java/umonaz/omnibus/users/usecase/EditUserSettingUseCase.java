package umonaz.omnibus.users.usecase;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.consent.domain.model.entity.UserConsentHistory;
import umonaz.omnibus.consent.port.out.UserConsentHistorySaver;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.command.UserSettingsPatchCommand;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.Setting;
import umonaz.omnibus.users.port.in.EditUserSettingService;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class EditUserSettingUseCase implements EditUserSettingService {

    private final UserLoader userLoader;
    private final UserConsentHistorySaver userConsentHistorySaver;
    private final AssetLoader assetLoader;

    @Override
    @Transactional
    public Users patch(final UUID userId, final UserSettingsPatchCommand command) {
        final Users user = userLoader.loadById(userId);
        final Setting setting = user.requireSetting();

        final List<UserConsentHistory> histories = command.toChangedConsentHistories(userId, setting);
        command.applyTo(setting);

        if (!histories.isEmpty()) {
            userConsentHistorySaver.execute(histories);
        }

        return user.applyUsedStorage(assetLoader.sumFileSizeByUploaderId(userId));
    }
}
