package umonaz.omnibus.relation.domain.projection.relation;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.group.GroupBy;
import com.querydsl.core.types.ConstructorExpression;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import umonaz.omnibus.asset.domain.model.QAsset;
import umonaz.omnibus.door.domain.model.QCurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.QCurrentSign;
import umonaz.omnibus.relation.domain.projection.current.RelationCurrentHandleResponse;
import umonaz.omnibus.relation.domain.projection.current.RelationCurrentPaintResponse;
import umonaz.omnibus.relation.domain.projection.current.RelationCurrentSignResponse;

@Getter
public final class RelationDecorationResponse {

    @JsonProperty("currentPaint")
    private final RelationCurrentPaintResponse relationCurrentPaintResponse;

    @JsonProperty("currentHandle")
    private final RelationCurrentHandleResponse relationCurrentHandleResponse;

    @JsonProperty("signs")
    private final List<RelationCurrentSignResponse> relationCurrentSignResponses;

    @QueryProjection
    public RelationDecorationResponse(
            final RelationCurrentPaintResponse relationCurrentPaintResponse,
            final RelationCurrentHandleResponse relationCurrentHandleResponse,
            final List<RelationCurrentSignResponse> relationCurrentSignResponses) {
        this.relationCurrentHandleResponse =
                relationCurrentHandleResponse.isNull() ? null : relationCurrentHandleResponse;
        this.relationCurrentPaintResponse = relationCurrentPaintResponse.isNull() ? null : relationCurrentPaintResponse;
        this.relationCurrentSignResponses = Objects.isNull(relationCurrentSignResponses)
                        || (!relationCurrentSignResponses.isEmpty())
                                && relationCurrentSignResponses.get(0).isNull()
                ? Collections.emptyList()
                : relationCurrentSignResponses;
    }

    public static ConstructorExpression<RelationDecorationResponse> of(
            final QCurrentDoorDecoration qCurrentDoorDecoration,
            final QAsset qHandleVariantImage,
            final QCurrentSign qCurrentSign) {
        return new QRelationDecorationResponse(
                RelationCurrentPaintResponse.of(qCurrentDoorDecoration.paint),
                RelationCurrentHandleResponse.of(
                        qCurrentDoorDecoration.handle,
                        qHandleVariantImage,
                        qCurrentDoorDecoration.currentHandleSettings),
                GroupBy.list(RelationCurrentSignResponse.of(qCurrentSign)));
    }
}
