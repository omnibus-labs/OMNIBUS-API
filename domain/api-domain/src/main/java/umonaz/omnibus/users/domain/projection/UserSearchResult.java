package umonaz.omnibus.users.domain.projection;

import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 인연 찾기 검색 결과에 실리는 사용자 한 명.
 *
 * <p>엔티티를 컨트롤러까지 올리지 않는다. {@code open-in-view: false} 라 트랜잭션이 끝난 뒤 LAZY 연관(문·프로필 이미지)을 건드리면 응답
 * 직렬화 시점에 터진다. 트랜잭션 안에서 필요한 값만 뽑아 둔다.
 *
 * @param userId 검색된 사용자 ID
 * @param name 이름을 마스킹하지 않는다. 검색은 「누구인지 알아보고 그 문으로 간다」가 목적이라, 가려 놓으면 결과 목록이 쓸모를 잃는다.
 *     연락처와 달리 이름·고유번호는 노출 여부를 설정으로 가르지 않는다
 * @param userCode 회원가입 고유번호
 * @param profileImageUrl 프로필 이미지 URL. 설정하지 않았으면 없다
 * @param doorId 검색 결과에서 바로 이동할 문. 문이 없는 사용자는 애초에 검색 대상이 아니라 비지 않는다
 */
public record UserSearchResult(UUID userId, String name, String userCode, String profileImageUrl, UUID doorId) {

    public static UserSearchResult of(final Users user) {
        return new UserSearchResult(
                user.getId(),
                user.getName(),
                user.getUserCode(),
                Objects.isNull(user.getImage()) ? null : user.getImage().getFullURI(),
                user.getDoor().getId());
    }
}
