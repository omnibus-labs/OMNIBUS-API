package umonaz.omnibus.relation.domain.projection.relation;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.asset.domain.model.QAsset;
import umonaz.omnibus.door.domain.model.QCurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.QCurrentSign;
import umonaz.omnibus.relation.domain.model.QRelation;
import umonaz.omnibus.users.domain.model.entity.QUsers;

@Getter
public final class RelationDetailReponse {

    private final String relationId;

    @JsonProperty("relation")
    private final String relationName;

    @JsonProperty("user")
    private final RelationUserReponse relationUserReponse;

    @JsonProperty("doorPreview")
    private final RelationDecorationResponse relationDecorationResponse;

    @QueryProjection
    public RelationDetailReponse(
            final UUID relationId,
            final String relationName,
            final RelationUserReponse relationUserReponse,
            final RelationDecorationResponse relationDecorationResponse) {
        this.relationId = relationId.toString();
        this.relationName = relationName;
        this.relationUserReponse = relationUserReponse;
        this.relationDecorationResponse = relationDecorationResponse;
    }

    public static ConstructorExpression<RelationDetailReponse> of(
            final QRelation qRelation,
            final QUsers user,
            QCurrentDoorDecoration qCurrentDoorDecoration,
            final QAsset qHandleVariantImage,
            final QCurrentSign qCurrentSign) {
        return new QRelationDetailReponse(
                qRelation.id,
                qRelation.relationName,
                RelationUserReponse.of(user),
                RelationDecorationResponse.of(qCurrentDoorDecoration, qHandleVariantImage, qCurrentSign));
    }
}
