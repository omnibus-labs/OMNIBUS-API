package umonaz.omnibus.relation.domain.projection.current;

import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.door.domain.model.QCurrentSign;
import umonaz.omnibus.relation.domain.projection.PositionResponse;

@Getter
public final class RelationCurrentSignResponse extends RelationCurrentDecorationResponse {

    private static final String POSITION_KEY = "position";

    private static final String WIDTH_KEY = "width";

    private static final String ASPECT_RATIO_KEY = "aspectRatio";

    private static final String DX_KEY = "dx";

    private static final String DY_KEY = "dy";

    private final Double width;

    private final PositionResponse position;

    private final Double aspectRatio;

    @QueryProjection
    public RelationCurrentSignResponse(
            final UUID id,
            final String imageUrl,
            final Double catalogWidth,
            final PositionResponse catalogPosition,
            final Double catalogAspectRatio,
            final Map<String, Object> settings) {
        super(id, imageUrl);
        this.width = savedNumber(settings, WIDTH_KEY, catalogWidth);
        this.position = savedPosition(settings, catalogPosition);
        this.aspectRatio = savedNumber(settings, ASPECT_RATIO_KEY, catalogAspectRatio);
    }

    public static ConstructorExpression<RelationCurrentSignResponse> of(final QCurrentSign qCurrentSign) {
        return new QRelationCurrentSignResponse(
                qCurrentSign.sign.id,
                qCurrentSign.sign.image.fullURI,
                qCurrentSign.sign.width,
                PositionResponse.of(qCurrentSign.sign.position),
                qCurrentSign.sign.aspectRatio,
                qCurrentSign.currentSignSetting.settings);
    }

    private static Double savedNumber(final Map<String, Object> settings, final String key, final Double catalogValue) {
        return saved(settings, key) instanceof Number number ? number.doubleValue() : catalogValue;
    }

    private static PositionResponse savedPosition(
            final Map<String, Object> settings, final PositionResponse catalogPosition) {
        if (!(saved(settings, POSITION_KEY) instanceof Map<?, ?> savedPosition)) {
            return catalogPosition;
        }

        Double dx = axis(savedPosition, DX_KEY);
        Double dy = axis(savedPosition, DY_KEY);

        return Objects.isNull(dx) || Objects.isNull(dy) ? catalogPosition : new PositionResponse(dx, dy);
    }

    private static Double axis(final Map<?, ?> position, final String key) {
        return position.get(key) instanceof Number number ? number.doubleValue() : null;
    }

    private static Object saved(final Map<String, Object> settings, final String key) {
        return Objects.isNull(settings) ? null : settings.get(key);
    }
}
