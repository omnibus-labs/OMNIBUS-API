package umonaz.omnibus.api.users.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 본인 프로필 응답.
 *
 * <p>타인 조회용 {@link UserResponse} 는 name·phoneNumber 를 마스킹 문자열로 덮어쓴다. 본인 조회는 마스킹하지 않으므로 응답 타입을 분리한다.
 *
 * <p>알림·마케팅·저장 용량은 {@link UserSettingsResponse} 담당이라 여기에 넣지 않는다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class UserMeResponse {

    @Schema(description = "사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private final String id;

    @Schema(description = "NICE 본인인증 기준 실명", example = "홍길동")
    private final String name;

    @Schema(
            description = "회원가입 고유번호. POST /account/sign-up/user-code/confirm 으로 확정하기 전에는 null",
            example = "APPLE-0042",
            nullable = true)
    private final String userCode;

    /** 하이픈 없는 DB 원본. 표시 형식은 앱이 정한다. */
    @Schema(description = "NICE 본인인증 휴대폰 번호(하이픈 없음)", example = "01012345678")
    private final String phoneNumber;

    @Schema(
            description = "프로필 이미지 URL. 설정하지 않았으면 null",
            example = "https://cdn.example.com/api/asset/abc123",
            nullable = true)
    private final String profileImageUrl;

    public static UserMeResponse ofMy(final Users user) {
        return UserMeResponse.builder()
                .id(user.getId().toString())
                .name(user.getName())
                .userCode(user.getUserCode())
                .phoneNumber(user.getPhoneNumber())
                .profileImageUrl(
                        Objects.isNull(user.getImage()) ? null : user.getImage().getFullURI())
                .build();
    }
}
