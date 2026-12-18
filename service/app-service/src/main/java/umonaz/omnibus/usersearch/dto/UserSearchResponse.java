package umonaz.omnibus.usersearch.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.projection.UserSearchResult;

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
