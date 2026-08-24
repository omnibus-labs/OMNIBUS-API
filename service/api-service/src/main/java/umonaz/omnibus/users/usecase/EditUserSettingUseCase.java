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

    /**
     * 설정 부분 수정. 전달된 필드만 반영하고 나머지는 유지한다.
     *
     * <p>마케팅·광고 동의는 설정값인 동시에 동의이므로, 값이 실제로 바뀔 때만 증적을 남긴다. 같은 값을 다시 보내는 요청으로 이력이 부풀지 않게 하기 위함이다.
     *
     * <p>저장은 더티체킹에 맡긴다({@code EditPostItUseCase} 와 동일).
     */
    @Override
    @Transactional
    public Users patch(final UUID userId, final UserSettingsPatchCommand command) {
        final Users user = userLoader.loadById(userId);
        final Setting setting = user.requireSetting();

        // 증적은 반드시 적용 전에 만든다 — 변경 전 값과 비교해야 하기 때문이다
        final List<UserConsentHistory> histories = command.toChangedConsentHistories(userId, setting);
        command.applyTo(setting);

        if (!histories.isEmpty()) {
            userConsentHistorySaver.execute(histories);
        }

        // 응답이 조회 API 와 같은 값을 내도록 사용 용량을 집계해 채운다. 쓰기 트랜잭션이라 컬럼에도 반영된다.
        return user.applyUsedStorage(assetLoader.sumFileSizeByUploaderId(userId));
    }
}
