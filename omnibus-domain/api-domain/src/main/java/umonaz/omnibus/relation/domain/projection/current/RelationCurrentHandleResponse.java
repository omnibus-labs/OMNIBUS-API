package umonaz.omnibus.relation.domain.projection.current;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import java.util.Map;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.decoration.domain.model.QHandle;
import umonaz.omnibus.relation.domain.projection.PositionResponse;

@Getter
public final class RelationCurrentHandleResponse extends RelationCurrentDecorationResponse {

    @JsonProperty("position")
    private final PositionResponse positionResponse;

    private final Map<String, Double> size;

    @QueryProjection
    public RelationCurrentHandleResponse(
            final UUID id,
            final String imageUrl,
            final PositionResponse positionResponse,
            final Map<String, Double> size) {
        super(id, imageUrl);
        this.positionResponse = positionResponse;
        this.size = size;
    }

    public static ConstructorExpression<RelationCurrentHandleResponse> of(QHandle qhandle) {
        return new QRelationCurrentHandleResponse(
                qhandle.id, qhandle.image.fullURI, PositionResponse.of(qhandle.position), qhandle.size);
    }
}
