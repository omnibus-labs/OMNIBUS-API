package umonaz.omnibus.usercode.port.out;

import java.util.Optional;
import java.util.UUID;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;

public interface UserCodeHoldSaver {

    /**
     * 아직 아무도 잡지 않은 번호일 때만 hold 를 만든다.
     *
     * <p>"비었는지 확인 후 저장" 을 두 번의 호출로 나누면 두 사용자가 같은 번호를 동시에 배정받는다. 저장소의 원자적 조건부 쓰기로 처리해야 한다.
     *
     * @return 예약에 성공하면 발급된 hold, 이미 다른 사용자가 잡고 있으면 {@link Optional#empty()}
     */
    public Optional<UserCodeHold> reserve(final UUID userId, final UserCode userCode);
}
