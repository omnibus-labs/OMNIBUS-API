package umonaz.omnibus.api.users.response;


import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.rdb.core.constant.GenderType;
import umonaz.omnibus.users.rdb.entity.Users;

@Getter
@RequiredArgsConstructor
@Builder
public final class UserResponse {

    private final String id;

    private final String name;

    private final String birthdate;

    private final String phoneNumber;

    private final String gender;

    private final String userCode;

    private final Long usedStorage;

    private final long totalStorage;

    public static UserResponse of(final Users user){
        return UserResponse.builder()
                           .id(user.getId().toString())
                           .name(user.getName())
                           .birthdate(user.getBirthdate().toString())
                           .phoneNumber(user.getPhoneNumber())
                           .gender(user.getGender().getGenderType().equals(GenderType.M)? "남자": "여자")
                           .userCode(user.getUserCode())
                           .usedStorage(user.getUsedStorage())
                           .totalStorage(user.getTotalStroage())
                           .build();
    }
}
