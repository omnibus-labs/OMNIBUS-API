package umonaz.omnibus.relation.domain.projection.common;

import java.util.UUID;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import lombok.Getter;
import umonaz.omnibus.users.domain.model.entity.QUsers;
@Getter
public final class RequesterResponse {

    private final String userId;

    private final String name;

    private final String userCode;

    private final String profileImageUrl;

    @QueryProjection
    public RequesterResponse(final UUID userId, final String name, final String userCode, final String profileImageUrl){
        this.userId = userId.toString();
        this.name = name;
        this.userCode = userCode;
        this.profileImageUrl = profileImageUrl;
    }

    public static ConstructorExpression<RequesterResponse> of(QUsers qUsers){
        return new QRequesterResponse(
            qUsers.id,
            qUsers.name,
            qUsers.userCode,
            qUsers.image.fullURI);
    }
}
