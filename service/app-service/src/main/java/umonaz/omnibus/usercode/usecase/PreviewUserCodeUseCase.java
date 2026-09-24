package umonaz.omnibus.usercode.usecase;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.usercode.domain.command.UserCodePreviewCommand;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.domain.model.UserCodePreview;
import umonaz.omnibus.usercode.exception.PrefixExhaustedException;
import umonaz.omnibus.usercode.exception.UserCodeAlreadyAssignedException;
import umonaz.omnibus.usercode.port.in.PreviewUserCodeService;
import umonaz.omnibus.usercode.port.out.UserCodeHoldSaver;
import umonaz.omnibus.usercode.port.out.UserCodeLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

/**
 * 고유번호 미리보기(생성하기 / 다시 생성하기).
 *
 * <p>확정된 번호는 DB 가, 예약 중인 번호는 hold 저장소가 알고 있다. 두 곳을 미리 합쳐 "가용 목록" 을 만들면 그 사이에 다른 사용자가 예약을 끝내는 창이
 * 생긴다. 그래서 DB 로 후보를 좁힌 뒤, 실제 배제는 원자적 예약({@link UserCodeHoldSaver#reserve}) 의 성공 여부로 판정한다. 예약에 실패한
 * 후보는 그 순간 누군가 잡고 있다는 뜻이므로 건너뛴다.
 *
 * <p>트랜잭션을 걸지 않는다. DB 조회 1회뿐이고, 열린 JPA 트랜잭션 안에서 Redis I/O 를 하면 컨텍스트가 얽힌다({@code UserFacade#withdrawUser}
 * 와 같은 이유).
 */
@UseCase
@RequiredArgsConstructor
public class PreviewUserCodeUseCase implements PreviewUserCodeService {

    private final UserLoader userLoader;
    private final UserCodeLoader userCodeLoader;
    private final UserCodeHoldSaver userCodeHoldSaver;

    private final SecureRandom random = new SecureRandom();

    @Override
    public UserCodePreview preview(final UUID userId, final UserCodePreviewCommand command) {
        final String prefix = UserCode.normalizePrefix(command.prefix());

        final Users user = userLoader.loadById(userId);
        if (!user.hasNoUserCode()) {
            throw new UserCodeAlreadyAssignedException();
        }

        final Set<Integer> assigned = new HashSet<>(userCodeLoader.loadAssignedSuffixes(prefix));
        final Set<Integer> excluded = Objects.isNull(command.excludeSuffixes()) ? Set.of() : command.excludeSuffixes();

        final List<Integer> candidates = new ArrayList<>(UserCode.CAPACITY_PER_PREFIX);
        for (int suffix = UserCode.MIN_SUFFIX; suffix <= UserCode.MAX_SUFFIX; suffix++) {
            if (!assigned.contains(suffix) && !excluded.contains(suffix)) {
                candidates.add(suffix);
            }
        }
        // 균등 무작위 배정. 섞어두고 앞에서부터 예약을 시도하면, 예약 경합으로 밀려도 남은 후보의 균등성이 유지된다.
        Collections.shuffle(candidates, random);

        final UserCodeHold hold = candidates.stream()
                .map(suffix -> userCodeHoldSaver.reserve(userId, new UserCode(prefix, suffix)))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseThrow(PrefixExhaustedException::new);

        return UserCodePreview.builder()
                .hold(hold)
                .remainingCount(UserCode.CAPACITY_PER_PREFIX - assigned.size())
                .build();
    }
}
