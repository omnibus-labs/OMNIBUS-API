package umonaz.omnibus.relation.domain.projection.relation;

import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.users.domain.model.entity.QUsers;

@Getter
public final class RelationUserReponse {

    private final String userId;

    private final String name;

    private final String userCode;

    private final String profileImageUrl;

    @QueryProjection
    public RelationUserReponse(
            final UUID userId, final String name, final String userCode, final String profileImageUrl) {
        this.userId = userId.toString();
        this.name = name;
        this.userCode = userCode;
        this.profileImageUrl = Objects.isNull(profileImageUrl) ? null : profileImageUrl;
    }

    public static ConstructorExpression<RelationUserReponse> of(QUsers users) {
        return new QRelationUserReponse(users.id, users.name, users.userCode, users.image.fullURI);
    }
}
