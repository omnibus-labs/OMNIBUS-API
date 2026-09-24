package umonaz.omnibus.userblock.facade;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.userblock.exception.SelfUserBlockException;
import umonaz.omnibus.userblock.projection.BlockedUser;
import umonaz.omnibus.userblock.rdb.entity.UserBlock;
import umonaz.omnibus.userblock.repository.UserBlockRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserBlockFacade {

    // repository
    private final UserBlockRepository userBlockRepository;
    private final UserRepository userRepository;

    /** 로그인 사용자가 차단한 사람 목록. 최근 차단 순. */
    @Transactional(readOnly = true)
    public List<BlockedUser> findBlockedUsers(final UUID blockerUserId) {
        return userBlockRepository.findAllByBlockerId(blockerUserId).stream()
                .map(UserBlock::getBlocked)
                .map(BlockedUser::of)
                .toList();
    }

    /**
     * 대상 사용자를 차단한다.
     *
     * <p>이미 차단한 상대면 아무것도 저장하지 않고 같은 응답을 돌려준다. 피드 「차단하기」는 목록을 갱신하지 않은 화면에서도 눌리고, 네트워크 재시도로도 같은
     * 요청이 두 번 온다. 그때마다 409 를 받아 앱이 「이미 차단됨」 토스트를 띄우는 것은 사용자가 원한 결과(차단됨)와 어긋난다.
     *
     * <p>없는 사용자는 {@link UserNotFoundException}(USER-003) 으로 막는다. 차단 전용 코드를 새로 파지 않는 것은 다른 조회 API 와
     * 사유가 같기 때문이다.
     */
    @Transactional
    public BlockedUser block(final UUID blockerUserId, final UUID blockedUserId) {
        if (blockerUserId.equals(blockedUserId)) {
            throw new SelfUserBlockException();
        }

        final Users blocked = userRepository.findWithDoorById(blockedUserId).orElseThrow(UserNotFoundException::new);

        if (!userBlockRepository.existsByBlockerIdAndBlockedId(blockerUserId, blockedUserId)) {
            userBlockRepository.save(UserBlock.of(userRepository.getReferenceById(blockerUserId), blocked));
        }

        return BlockedUser.of(blocked);
    }

    /**
     * 차단을 해제한다.
     *
     * <p>차단 관계가 없어도 성공으로 본다. 해제의 결과는 「차단되어 있지 않다」이고 그 상태는 이미 만족한다. 목록에서 두 번 누르거나 다른 기기에서 먼저 해제한
     * 경우까지 404 로 돌려주면 앱이 처리할 것이 없는 실패를 떠안는다.
     */
    @Transactional
    public void unblock(final UUID blockerUserId, final UUID blockedUserId) {
        userBlockRepository.deleteByBlockerIdAndBlockedId(blockerUserId, blockedUserId);
    }
}
