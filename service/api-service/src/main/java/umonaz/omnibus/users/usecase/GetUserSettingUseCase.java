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

    /**
     * 설정 조회.
     *
     * <p>백필 마이그레이션 이전에 만들어진 사용자는 설정 embeddable 이 null 일 수 있어 {@code requireSetting()} 으로 채운 뒤 반환한다. 읽기
     * 트랜잭션이라 채운 값이 DB 에 반영되지는 않지만, 응답이 깨지지 않는다.
     *
     * <p>사용 용량도 같은 방식으로 조회 시점에 집계해 채운다. used_storage 컬럼을 업로드마다 증감시키지 않으므로, 자산이 지워져도 다음 조회에서 저절로 맞는다.
     */
    @Override
    @Transactional(readOnly = true)
    public Users execute(final UUID userId) {
        final Users user = userLoader.loadById(userId);
        user.requireSetting();
        return user.applyUsedStorage(assetLoader.sumFileSizeByUploaderId(userId));
    }
}
