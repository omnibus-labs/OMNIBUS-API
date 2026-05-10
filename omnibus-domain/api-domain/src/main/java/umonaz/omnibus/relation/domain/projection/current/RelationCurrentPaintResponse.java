package umonaz.omnibus.relation.domain.projection.current;

import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.decoration.domain.model.QPaint;

@Getter
public final class RelationCurrentPaintResponse extends RelationCurrentDecorationResponse {

    private final String handleColorName;

    private final Double aspectRatio;

    @QueryProjection
    public RelationCurrentPaintResponse(
            final UUID id, final String imageUrl, final String handleColorName, final Double aspectRatio) {
        super(id, imageUrl);
        this.handleColorName = handleColorName;
        this.aspectRatio = aspectRatio;
    }

    public static ConstructorExpression<RelationCurrentPaintResponse> of(QPaint qPaint) {
        return new QRelationCurrentPaintResponse(
                qPaint.id, qPaint.image.fullURI, qPaint.handleColorName, qPaint.paintAspectRatio);
    }
}
