package umonaz.omnibus.users.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.model.constant.GenderType;
import umonaz.omnibus.users.domain.model.entity.Users;

@Getter
@RequiredArgsConstructor
@Builder
public final class UserResponse {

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
