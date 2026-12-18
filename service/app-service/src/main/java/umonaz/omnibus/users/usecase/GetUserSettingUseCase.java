package umonaz.omnibus.users.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.GetUserSettingService;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class GetUserSettingUseCase implements GetUserSettingService {

    private final UserLoader userLoader;

    private final AssetLoader assetLoader;

    @Override
    @Transactional(readOnly = true)
    public Users execute(final UUID userId) {
        final Users user = userLoader.loadById(userId);
        user.requireSetting();
        return user.applyUsedStorage(assetLoader.sumFileSizeByUploaderId(userId));
    }
}
