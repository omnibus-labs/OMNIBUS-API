package umonaz.omnibus.usercode.facade;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import umonaz.omnibus.usercode.domain.command.UserCodeConfirmCommand;
import umonaz.omnibus.usercode.domain.command.UserCodePreviewCommand;
import umonaz.omnibus.usercode.domain.model.UserCodeAvailability;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.domain.model.UserCodePreview;
import umonaz.omnibus.usercode.exception.HoldExpiredException;
import umonaz.omnibus.usercode.port.in.ConfirmUserCodeService;
import umonaz.omnibus.usercode.port.in.GetUserCodeAvailabilityService;
import umonaz.omnibus.usercode.port.in.PreviewUserCodeService;
import umonaz.omnibus.usercode.port.out.UserCodeHoldDeleter;
import umonaz.omnibus.usercode.port.out.UserCodeHoldLoader;
import umonaz.omnibus.usercode.service.UserCodeService;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 회원가입 고유번호 파사드.
 *
 * <p>hold 저장소(Redis) 접근을 트랜잭션 밖에 두기 위해 여기서 조율한다. UseCase 안에서 Redis 를 만지면 JPA 트랜잭션이 열린 채로 외부 I/O 를
 * 하게 된다({@code UserFacade#withdrawUser} 와 같은 이유).
 */
@Service
@RequiredArgsConstructor
public class UserCodeFacade implements UserCodeService {

    private final PreviewUserCodeService previewUserCodeService;
    private final ConfirmUserCodeService confirmUserCodeService;
    private final GetUserCodeAvailabilityService getUserCodeAvailabilityService;
    private final UserCodeHoldLoader userCodeHoldLoader;
    private final UserCodeHoldDeleter userCodeHoldDeleter;

    /**
     * 새 번호를 배정하기 전에 이 사용자가 붙잡고 있던 예약을 풀어 준다.
     *
     * <p>풀지 않으면 재생성 한 번마다 번호가 하나씩 묶인다. 사용자가 마음에 드는 번호가 나올 때까지 눌러대면 같은 prefix 를 쓰는 다른 사용자의 가용 번호가
     * 10분 동안 계속 줄어든다.
     *
     * <p>클라이언트가 보낸 holdId 에만 의존하지 않고 사용자 인덱스도 함께 본다. holdId 를 보내지 않거나 앱을 다시 켜서 잃어버린 경우에도 사용자당 예약이
     * 하나로 유지되어야 하기 때문이다.
     *
     * <p>남의 hold ID 를 보내 남의 예약을 푸는 일이 없도록 소유자를 확인한다. 이미 만료됐거나 없는 hold 는 조용히 넘긴다 — 새 번호를 받는 게 목적이라
     * 실패시킬 이유가 없다.
     */
    @Override
    public UserCodePreview previewUserCode(final UUID userId, final UserCodePreviewCommand command) {
        Stream.concat(
                        Optional.ofNullable(command.previousHoldId()).flatMap(userCodeHoldLoader::loadById).stream(),
                        userCodeHoldLoader.loadByUserId(userId).stream())
                .filter(hold -> hold.userId().equals(userId))
                .forEach(userCodeHoldDeleter::delete);

        return previewUserCodeService.preview(userId, command);
    }

    /**
     * hold 조회 → 확정(트랜잭션) → hold 해제 순으로 진행한다.
     *
     * <p>확정이 실패하면 hold 는 남는다. 앱이 재생성으로 유도하고 남은 hold 는 TTL 로 사라지므로 별도 보정이 필요 없다.
     */
    @Override
    public Users confirmUserCode(final UUID userId, final UserCodeConfirmCommand command) {
        final UserCodeHold hold = Optional.ofNullable(command.holdId())
                .flatMap(userCodeHoldLoader::loadById)
                .orElseThrow(HoldExpiredException::new);

        final Users confirmed = confirmUserCodeService.confirm(userId, hold, command.userCode());

        userCodeHoldDeleter.delete(hold);
        return confirmed;
    }

    @Override
    public UserCodeAvailability findAvailability(final String prefix) {
        return getUserCodeAvailabilityService.execute(prefix);
    }
}
