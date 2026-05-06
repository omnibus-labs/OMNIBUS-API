package umonaz.omnibus.api.index;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.model.entity.Users;

import java.util.Objects;

@Getter
@RequiredArgsConstructor
@Builder
public final class IndexResponse {

    private final String name;

    private final String userCode;

    private final String profileImageUrl;

    private final String doorId;

    public static IndexResponse of(final Users user){
        return IndexResponse.builder()
                            .name("정보 보호를 위해 제공하지 않습니다.(추후 제공)")
                            .userCode(user.getUserCode())
                            .profileImageUrl( Objects.isNull(user.getImage())? null: user.getImage().getFullURI() )
                            .doorId( user.getDoor().getId().toString() )
                            .build();
    }

}
