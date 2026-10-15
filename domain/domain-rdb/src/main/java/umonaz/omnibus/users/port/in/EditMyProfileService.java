package umonaz.omnibus.users.port.in;

import java.util.UUID;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface EditMyProfileService {

    /**
     * 프로필 이미지를 교체한다.
     *
     * @param profileImageAssetId 연결할 Asset ID. {@code null} 이면 해제.
     */
    Users patchProfileImage(final UUID userId, final UUID profileImageAssetId);
}
