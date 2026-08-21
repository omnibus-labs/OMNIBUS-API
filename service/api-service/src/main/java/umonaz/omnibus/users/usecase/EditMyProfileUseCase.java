package umonaz.omnibus.users.usecase;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.asset.exception.AssetNotOwnedException;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.EditMyProfileService;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class EditMyProfileUseCase implements EditMyProfileService {

    private final UserLoader userLoader;
    private final AssetLoader assetLoader;

    /**
     * 프로필 이미지 교체. {@code profileImageAssetId} 가 null 이면 해제한다.
     *
     * <p>본인이 업로드한 이미지 에셋만 연결할 수 있다. 소유자가 없는 공용 에셋(시드로 넣은 서비스 리소스)도 거부한다.
     *
     * <p>응답 변환이 트랜잭션 밖에서 일어나므로 LAZY 인 image 를 미리 로딩해 두어야 한다({@code loadWithDoorById}).
     *
     * <p>저장은 더티체킹에 맡긴다({@code EditUserSettingUseCase} 와 동일).
     */
    @Override
    @Transactional
    public Users patchProfileImage(final UUID userId, final UUID profileImageAssetId) {
        final Users user = userLoader.loadWithDoorById(userId);

        if (Objects.isNull(profileImageAssetId)) {
            user.changeImage(null);
            return user;
        }

        final Asset asset = assetLoader.loadById(profileImageAssetId);
        if (!asset.isUploadedBy(userId)) {
            throw new AssetNotOwnedException();
        }
        if (!asset.isImage()) {
            throw new AssetNotImageException();
        }

        user.changeImage(asset);
        return user;
    }
}
