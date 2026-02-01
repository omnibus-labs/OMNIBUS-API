package umonaz.omnibus.api.me.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.model.entity.Users;

@Getter
@RequiredArgsConstructor
@Builder
public class MeResponse {
    private final String userName;
    private final String profileImageUrl;
    private final String userCode;
    private final Long usedStorage;
    private final Long totalStorage;

    public static MeResponse of(final Users users){
        return MeResponse.builder()
                         .userName(users.getName())
                         .userCode(users.getUserCode())
                         .usedStorage(users.getUsedStorage())
                         .totalStorage(users.getTotalStroage())
                         .build();
    }
}
