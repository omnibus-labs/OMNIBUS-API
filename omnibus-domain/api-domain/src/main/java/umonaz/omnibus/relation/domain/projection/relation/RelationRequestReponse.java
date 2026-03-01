package umonaz.omnibus.relation.domain.projection.relation;

import java.sql.Timestamp;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import lombok.Getter;
import umonaz.omnibus.relation.domain.projection.common.RequesterResponse;
import umonaz.omnibus.relation.domain.model.QRelation;

@Getter
public final class RelationRequestReponse {

    private final String requestId;

    @JsonProperty("requester")
    private final RequesterResponse requesterResponse;

    private final String createdAt;

    @QueryProjection
    public RelationRequestReponse(final UUID requestId, final RequesterResponse requesterResponse, final Timestamp createAt){
        this.requestId = requestId.toString();
        this.requesterResponse = requesterResponse;
        this.createdAt = createAt.toString();
    }

    public static ConstructorExpression<RelationRequestReponse> of(final QRelation qRelation){
         return new QRelationRequestReponse(qRelation.id, RequesterResponse.of(qRelation.user), qRelation.createdAt);
    }
}
