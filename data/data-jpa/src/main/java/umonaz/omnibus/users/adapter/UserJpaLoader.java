package umonaz.omnibus.users.adapter;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotInvalidException;
import umonaz.omnibus.users.port.out.UserLoader;
import umonaz.omnibus.users.repository.UserRepository;

@Loader
@RequiredArgsConstructor
public class UserJpaLoader implements UserLoader {

    private final UserRepository userRepository;

    @Override
    public Users loadById(UUID userId) {
        return userRepository.findById(userId).orElseThrow(() -> new UserNotInvalidException("등록된 사용자가 아닙니다."));
    }

    @Override
    public Users loadForUpdateById(final UUID userId) {
        return userRepository
                .findForUpdateById(userId)
                .orElseThrow(() -> new UserNotInvalidException("등록된 사용자가 아닙니다."));
    }

    @Override
    public Users loadWithDoorById(UUID userId) {
        return userRepository.findWithDoorById(userId).orElseThrow(() -> new UserNotInvalidException("등록된 사용자가 아닙니다."));
    }

    @Override
    public Users loadWithDetailsById(UUID userId) {
        Users user = userRepository
                .findWithDetailsById(userId)
                .orElseThrow(() -> new UserNotInvalidException("등록된 사용자가 아닙니다."));
        if (user.getDoor() != null
                && user.getDoor().getCurrentDoorDecoration() != null
                && user.getDoor().getCurrentDoorDecoration().getHandle() != null) {
            user.getDoor().getCurrentDoorDecoration().getHandle().getVariants().size();
        }
        return user;
    }

    @Override
    public Users loadByUserCode(String userCode) {
        return userRepository.findByUserCode(userCode).orElseThrow(() -> new UserNotInvalidException("등록된 사용자가 아닙니다."));
    }

    @Override
    public List<Users> load() {
        return userRepository.findAll();
    }

    @Override
    public List<Users> loadByIds(List<UUID> userIds) {
        return userRepository.findByIdIn(userIds);
    }

    @Override
    public Page<Users> loadPageById(final UUID userId, final Pageable pageable) {
        return userRepository.findFeedCandidates(userId, pageable);
    }
}
