package umonaz.omnibus.relation.domain.projection.relation;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import java.sql.Timestamp;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.relation.domain.model.QRelation;
import umonaz.omnibus.relation.domain.projection.RequesterResponse;
import umonaz.omnibus.utils.KstTime;

@Getter
public final class RelationRequesterReponse {

    private final String requestId;

    @JsonProperty("requester")
    private final RequesterResponse requesterResponse;

    private final String createdAt;

    // 확인 여부와 확인 시각은 read_at 한 컬럼에서 나온다. (NULL = 미확인)
    @JsonProperty("isRead")
    private final boolean read;

    private final String readAt;

    @QueryProjection
    public RelationRequesterReponse(
            final UUID requestId,
            final RequesterResponse requesterResponse,
            final Timestamp createAt,
            final Timestamp readAt) {
        this.requestId = requestId.toString();
        this.requesterResponse = requesterResponse;
        this.createdAt = KstTime.iso(createAt);
        this.read = readAt != null;
        this.readAt = KstTime.iso(readAt);
    }

    public static ConstructorExpression<RelationRequesterReponse> of(final QRelation qRelation) {
        return new QRelationRequesterReponse(
                qRelation.id, RequesterResponse.of(qRelation.user), qRelation.createdAt, qRelation.readAt);
    }
}
