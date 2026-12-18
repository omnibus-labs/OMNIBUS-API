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

    @Transactional(readOnly = true)
    public List<BlockedUser> findBlockedUsers(final UUID blockerUserId) {
        return userBlockRepository.findAllByBlockerId(blockerUserId).stream()
                .map(UserBlock::getBlocked)
                .map(BlockedUser::of)
                .toList();
    }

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

    @Transactional
    public void unblock(final UUID blockerUserId, final UUID blockedUserId) {
        userBlockRepository.deleteByBlockerIdAndBlockedId(blockerUserId, blockedUserId);
    }
}
