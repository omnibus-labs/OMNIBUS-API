package umonaz.omnibus.api.userblock.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.userblock.projection.BlockedUser;

/**
 * 차단한 사용자 응답.
 *
 * <p>타인 조회용 {@code UserResponse} 는 name 을 마스킹하지만 여기서는 실명을 그대로 내려준다. 본인이 직접 차단한 상대라 이미 아는 정보이고,
 * 마스킹하면 목록에서 누구를 해제하는지 분간할 수 없다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class BlockedUserResponse {

    @Schema(description = "차단한 사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private final String userId;

    @Schema(description = "사용자 이름", example = "홍길동")
    private final String name;

    @Schema(description = "회원가입 고유번호", example = "APPLE-0042", nullable = true)
    private final String userCode;

    @Schema(
            description = "프로필 이미지 URL. 설정하지 않았으면 null",
            example = "https://cdn.example.com/api/asset/abc123",
            nullable = true)
    private final String profileImageUrl;

    public static BlockedUserResponse of(final BlockedUser blockedUser) {
        return BlockedUserResponse.builder()
                .userId(blockedUser.userId().toString())
                .name(blockedUser.name())
                .userCode(blockedUser.userCode())
                .profileImageUrl(blockedUser.profileImageUrl())
                .build();
    }
}
