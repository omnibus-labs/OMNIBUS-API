package umonaz.omnibus.users.adapter;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.users.port.out.LastLoginRecorder;
import umonaz.omnibus.users.repository.UserRepository;

@Saver
@RequiredArgsConstructor
public class LastLoginJpaRecorder implements LastLoginRecorder {

    private final UserRepository userRepository;

    @Override
    public void record(final UUID userId, final LocalDateTime loggedInAt) {
        userRepository.updateLastLoginAt(userId, loggedInAt);
    }
}
