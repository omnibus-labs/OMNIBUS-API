package umonaz.omnibus.users.port.out;

import java.time.LocalDateTime;
import java.util.UUID;

public interface LastLoginRecorder {

    public void record(final UUID userId, final LocalDateTime loggedInAt);
}
