package umonaz.omnibus.users.port.in;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface GetUserService {

    public Users execute(final String userCode);

    public Users execute(final UUID userId);

    /**
     * 본인 프로필 조회용. 프로필 이미지(LAZY)까지 함께 로딩한다.
     *
     * <p>{@link #execute(UUID)} 는 도어 장식·낙서·포스트잇까지 fetch join 하므로 프로필 카드에는 과하다.
     */
    public Users executeForProfile(final UUID userId);

    public List<Users> execute();

    public List<Users> execute(List<UUID> userIds);

    public List<Users> execute(final UUID userId, Pageable pageable);
}
