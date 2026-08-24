package umonaz.omnibus.usercode.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.exception.HoldMismatchException;
import umonaz.omnibus.usercode.exception.UserCodeAlreadyAssignedException;
import umonaz.omnibus.usercode.port.in.ConfirmUserCodeService;
import umonaz.omnibus.usercode.port.out.UserCodeSaver;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

/**
 * 고유번호 확정.
 *
 * <p>hold 만으로는 유일성을 보장할 수 없다. hold 저장소와 DB 는 서로 다른 저장소라 hold 가 만료된 직후의 틈에서 두 사용자가 같은 번호를 확정할 수 있다.
 * 최종 판정은 {@code uk_users_userCode} 유니크 제약이 하고, 여기서는 그 충돌을 앱이 이해할 수 있는 {@code USER_CODE_TAKEN} 으로
 * 번역한다.
 */
@UseCase
@RequiredArgsConstructor
public class ConfirmUserCodeUseCase implements ConfirmUserCodeService {

    private final UserLoader userLoader;
    private final UserCodeSaver userCodeSaver;

    @Override
    @Transactional
    public Users confirm(final UUID userId, final UserCodeHold hold, final String requestedUserCode) {
        final UserCode requested = UserCode.parse(requestedUserCode);

        // 남의 hold 로 확정하거나, 화면에 보인 번호와 다른 번호를 확정하려는 요청을 막는다.
        if (!hold.userId().equals(userId) || !hold.userCode().equals(requested)) {
            throw new HoldMismatchException();
        }

        final Users user = userLoader.loadById(userId);
        if (!user.hasNoUserCode()) {
            throw new UserCodeAlreadyAssignedException();
        }

        user.assignUserCode(requested.value());
        // 확정 시각(updatedAt)은 auditing 이 flush 시점에 채운다 — 응답의 assignedAt 이 곧 이 값이다.
        userCodeSaver.flushAssignment();

        return user;
    }
}
