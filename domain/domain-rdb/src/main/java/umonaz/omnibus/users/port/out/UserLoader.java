package umonaz.omnibus.users.port.out;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface UserLoader {

    public Users loadById(final UUID userId);

    public Users loadForUpdateById(final UUID userId);

    public Users loadWithDoorById(final UUID userId);

    public Users loadWithDetailsById(final UUID userId);

    public Users loadByUserCode(final String userCode);

    public List<Users> load();

    public List<Users> loadByIds(final List<UUID> userIds);

    public Page<Users> loadPageById(final UUID userId, Pageable pageable);
}
