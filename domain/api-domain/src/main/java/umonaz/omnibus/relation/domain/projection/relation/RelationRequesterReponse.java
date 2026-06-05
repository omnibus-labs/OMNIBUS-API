package umonaz.omnibus.relation.domain.projection.relation;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import java.sql.Timestamp;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.relation.domain.model.QRelation;
import umonaz.omnibus.relation.domain.projection.RequesterResponse;

@Getter
public final class RelationRequesterReponse {

    private final String requestId;

    @JsonProperty("requester")
    private final RequesterResponse requesterResponse;

    private final String createdAt;

    @QueryProjection
    public RelationRequesterReponse(
            final UUID requestId, final RequesterResponse requesterResponse, final Timestamp createAt) {
        this.requestId = requestId.toString();
        this.requesterResponse = requesterResponse;
        this.createdAt = createAt.toString();
    }

    public static ConstructorExpression<RelationRequesterReponse> of(final QRelation qRelation) {
        return new QRelationRequesterReponse(qRelation.id, RequesterResponse.of(qRelation.user), qRelation.createdAt);
    }
}
