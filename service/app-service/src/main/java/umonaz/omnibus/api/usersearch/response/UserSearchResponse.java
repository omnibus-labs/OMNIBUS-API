package umonaz.omnibus.api.usersearch.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.projection.UserSearchResult;

/**
 * 인연 찾기 검색 결과 한 명.
 *
 * <p>타인 조회용 {@code UserResponse} 는 name 을 마스킹하지만 여기서는 실명을 그대로 내려준다. 이름으로 찾은 결과를 이름으로 못 알아보면 목록에서
 * 누구를 고를지 정할 수 없다.
 *
 * <p>연락처(phoneNumber)는 넣지 않는다. 번호는 「찾는 열쇠」로만 쓰고 결과로는 돌려주지 않는다. 검색된 것만으로 상대 번호가 확인되면 「연락처 검색 허용」이
 * 번호를 알려 주는 설정이 되어 버린다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class UserSearchResponse {

    @Schema(description = "사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private final String id;

    @Schema(description = "사용자 이름", example = "홍길동")
    private final String name;

    @Schema(description = "회원가입 고유번호", example = "APPLE-0042")
    private final String userCode;

    @Schema(
            description = "프로필 이미지 URL. 설정하지 않았으면 null",
            example = "https://cdn.example.com/api/asset/abc123",
            nullable = true)
    private final String profileImageUrl;

    @Schema(description = "이 사용자의 문 ID. 결과를 눌렀을 때 이동할 곳", example = "660e8400-e29b-41d4-a716-446655440001")
    private final String doorId;

    public static UserSearchResponse of(final UserSearchResult userSearchResult) {
        return UserSearchResponse.builder()
                .id(userSearchResult.userId().toString())
                .name(userSearchResult.name())
                .userCode(userSearchResult.userCode())
                .profileImageUrl(userSearchResult.profileImageUrl())
                .doorId(
                        Objects.isNull(userSearchResult.doorId())
                                ? null
                                : userSearchResult.doorId().toString())
                .build();
    }
}
