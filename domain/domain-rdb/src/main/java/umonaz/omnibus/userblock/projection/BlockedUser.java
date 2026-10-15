package umonaz.omnibus.userblock.projection;

import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 차단 목록에 실리는 사용자 한 명.
 *
 * <p>엔티티를 그대로 컨트롤러까지 올리지 않는다. {@code open-in-view: false} 라 트랜잭션이 끝난 뒤 LAZY 연관(프로필 이미지)을 건드리면
 * 응답 직렬화 시점에 터진다. 트랜잭션 안에서 필요한 값만 뽑아 둔다.
 *
 * @param userId 차단당한 사용자 ID
 * @param name 본인이 직접 차단한 상대라 마스킹하지 않는다. 목록에서 누구인지 못 알아보면 해제할 수 없다
 * @param userCode 회원가입 고유번호. 미확정 사용자는 없다
 * @param profileImageUrl 프로필 이미지 URL. 설정하지 않았으면 없다
 */
public record BlockedUser(UUID userId, String name, String userCode, String profileImageUrl) {

    public static BlockedUser of(final Users blocked) {
        return new BlockedUser(
                blocked.getId(),
                blocked.getName(),
                blocked.getUserCode(),
                Objects.isNull(blocked.getImage()) ? null : blocked.getImage().getFullURI());
    }
}
