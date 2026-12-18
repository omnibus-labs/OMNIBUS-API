package umonaz.omnibus.users.port.in;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface GetUserService {

    public Users execute(final String userCode);

    public Users execute(final UUID userId);

    public Users executeForProfile(final UUID userId);

    public List<Users> execute();

    public List<Users> execute(List<UUID> userIds);

    public List<Users> execute(final UUID userId, Pageable pageable);
}
