package umonaz.omnibus.users.usecase;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.EditUserService;
import umonaz.omnibus.users.port.out.UserLoader;
import umonaz.omnibus.users.port.out.UserSaver;

@UseCase
@RequiredArgsConstructor
public class EditUserUseCase implements EditUserService {

    private final UserLoader userLoader;
    private final UserSaver userSaver;

    /**
     * 사용자에게 문이 없을 때만 문을 붙인다.
     *
     * <p>예전에는 트랜잭션 밖에서 읽어 둔 사용자에 문을 붙여 통째로 {@code save}(병합)했다. 읽은 시점과 저장 시점 사이에 다른 요청이
     * 문을 만들어 두면(가입 직후 {@code GET /api/mydoor} 가 겹쳐 불리거나 온보딩과 겹치는 경우) 그 문을 새 문으로 덮어써 앞의 문이 고아로
     * 남았다. 고아 문은 Universe 목록에서 NPE(500)를 냈다.
     *
     * <p>사용자 행을 잠그고 다시 읽어, 그 시점에도 문이 없을 때만 붙인다. 이미 있으면 {@code door} 는 버리고 저장하지 않는다. 잠근 채 읽은
     * 영속 상태의 사용자를 고치므로 오래된 스냅샷이 방 등 다른 칸을 덮어쓰지도 않는다.
     */
    @Override
    @Transactional
    public Users attachDoorIfAbsent(final UUID userId, final Door door) {
        final Users user = userLoader.loadForUpdateById(userId);
        if (Objects.nonNull(user.getDoor())) {
            return user;
        }
        return userSaver.execute(user.setRelationShip(door));
    }
}
