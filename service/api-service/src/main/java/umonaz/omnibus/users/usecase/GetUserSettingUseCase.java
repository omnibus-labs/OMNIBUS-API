package umonaz.omnibus.users.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.GetUserSettingService;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class GetUserSettingUseCase implements GetUserSettingService {

    private final UserLoader userLoader;

    /**
     * 설정 조회.
     *
     * <p>백필 마이그레이션 이전에 만들어진 사용자는 설정 embeddable 이 null 일 수 있어 {@code requireSetting()} 으로 채운 뒤 반환한다. 읽기
     * 트랜잭션이라 채운 값이 DB 에 반영되지는 않지만, 응답이 깨지지 않는다.
     */
    @Override
    @Transactional(readOnly = true)
    public Users execute(final UUID userId) {
        final Users user = userLoader.loadById(userId);
        user.requireSetting();
        return user;
    }
}
