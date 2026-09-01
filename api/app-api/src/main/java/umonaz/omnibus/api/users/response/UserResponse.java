package umonaz.omnibus.api.users.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.model.constant.GenderType;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 타인 조회용 사용자 응답.
 *
 * <p>이름·연락처·생년월일을 모두 가린다. 앞서는 이름과 연락처만 가리고 생년월일은 8자리 원본을 그대로
 * 내려, 로그인한 아무나 {@code GET /api/users} 한 번으로 전 사용자의 생일을 받아 갈 수 있었다. 가릴 것을
 * 정하는 기준이 「이름인가」가 아니라 「본인을 특정하는 값인가」라면 생년월일도 같은 쪽이다.
 *
 * <p>성별·고유번호·저장 용량은 남긴다. 피드가 그리는 값이고 개인을 특정하지 않는다.
 *
 * <p>본인 조회는 {@link UserMeResponse} 가 맡아 가리지 않는다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class UserResponse {

    /** 타인에게 내려주지 않는 값 자리에 넣는 문구. 필드를 지우지 않는 것은 앱의 응답 계약을 깨지 않기 위해서다. */
    private static final String MASKED = "정보 보호를 위해 제공하지 않습니다.(추후 제공)";

    private final String id;

    private final String name;

    private final String birthdate;

    private final String phoneNumber;

    private final String gender;

    private final String userCode;

    private final Long usedStorage;

    private final Long totalStorage;

    public static UserResponse of(final Users user) {
        return UserResponse.builder()
                .id(user.getId().toString())
                .name(MASKED)
                .birthdate(MASKED)
                .phoneNumber(MASKED)
                .gender(user.getGender().getGenderType().equals(GenderType.M) ? "남자" : "여자")
                .userCode(user.getUserCode())
                .usedStorage(user.getUsedStorage())
                .totalStorage(user.getTotalStroage())
                .build();
    }
}
