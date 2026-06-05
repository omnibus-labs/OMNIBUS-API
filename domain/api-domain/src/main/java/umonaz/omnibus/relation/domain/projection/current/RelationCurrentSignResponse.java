package umonaz.omnibus.relation.domain.projection.current;

import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.door.domain.model.QCurrentSign;
import umonaz.omnibus.relation.domain.projection.PositionResponse;

@Getter
public final class RelationCurrentSignResponse extends RelationCurrentDecorationResponse {

    private final Double width;

    private final PositionResponse position;

    private final Double aspectRatio;

    @QueryProjection
    public RelationCurrentSignResponse(
            final UUID id,
            final String imageUrl,
            final Double width,
            final PositionResponse position,
            final Double aspectRatio) {
        super(id, imageUrl);
        this.width = width;
        this.position = Objects.isNull(position) ? null : position;
        this.aspectRatio = aspectRatio;
    }

    public static ConstructorExpression<RelationCurrentSignResponse> of(final QCurrentSign qCurrentSign) {
        return new QRelationCurrentSignResponse(
                qCurrentSign.sign.id,
                qCurrentSign.sign.image.fullURI,
                qCurrentSign.sign.width,
                PositionResponse.of(qCurrentSign.sign.position),
                qCurrentSign.sign.aspectRatio);
    }
}
