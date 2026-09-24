package umonaz.omnibus.relation.domain.projection.relation;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import java.sql.Timestamp;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.relation.domain.model.QRelation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.domain.projection.RequesterResponse;
import umonaz.omnibus.utils.KstTime;

@Getter
public final class RelationTargetUserResponse {

    private final String requestId;

    @JsonProperty("targetUser")
    private final RequesterResponse requesterResponse;

    // 목록에 남는 상태는 대기중(pending)과 수락됨(accepted) 두 가지뿐이다.
    // 거절/만료는 애초에 조회되지 않으므로 값으로 내려가지 않는다.
    private final String status;

    private final String createdAt;

    @QueryProjection
    public RelationTargetUserResponse(
            final UUID requestId,
            final RequesterResponse requesterResponse,
            final Status status,
            final Timestamp createAt) {
        this.requestId = requestId.toString();
        this.requesterResponse = requesterResponse;
        this.status = status.getStatus();
        this.createdAt = KstTime.iso(createAt);
    }

    public static ConstructorExpression<RelationTargetUserResponse> of(final QRelation qRelation) {
        return new QRelationTargetUserResponse(
                qRelation.id, RequesterResponse.of(qRelation.relationUser), qRelation.status, qRelation.createdAt);
    }
}
