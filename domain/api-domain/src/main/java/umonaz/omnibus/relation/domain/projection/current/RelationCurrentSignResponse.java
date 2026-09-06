package umonaz.omnibus.relation.domain.projection.current;

import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.door.domain.model.QCurrentSign;
import umonaz.omnibus.relation.domain.projection.PositionResponse;

/**
 * 인연 목록의 문 미리보기에 담기는 표지판 하나.
 *
 * <p>좌표는 문 주인이 저장한 layout({@code current_sign.current_sign_setting} JSON)에서 읽는다.
 * 예전에는 {@link umonaz.omnibus.decoration.domain.model.Sign} 카탈로그의 기본값을 그대로 내보냈다.
 * 카탈로그 값은 「이 표지판은 원래 여기에 붙는다」는 뜻이라, 문 주인이 MY DOOR 에서 표지판을 옮겨도
 * 인연 탭에서는 옮기기 전 자리에 그려졌다. 같은 문을 Door·Universe API 로 보면 저장된 자리에
 * 그려지므로, 같은 사용자의 같은 문이 화면마다 다르게 보였다.
 *
 * <p>저장 layout 이 없으면 카탈로그 값으로 돌아간다. {@code CurrentSignSetting.of(Sign)} 이 저장
 * 시점에 카탈로그 값을 먼저 깔고 사용자 설정을 덮어쓰므로 보통은 세 값이 모두 들어 있지만, 그 로직이
 * 생기기 전에 저장된 행이나 일부 키만 담긴 행이 있을 수 있다. 그런 행에서 좌표를 통째로 잃는 것보다
 * 카탈로그 자리에 그리는 편이 낫다.
 */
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

    /**
     * @param catalogWidth 카탈로그 기본값. 저장 layout 에 값이 없을 때만 쓴다.
     * @param catalogPosition 카탈로그 기본 좌표. 위와 같다.
     * @param catalogAspectRatio 카탈로그 기본 비율. 위와 같다.
     * @param settings 문 주인이 저장한 layout. 표지판이 없는 문(left join 결과가 비어 있음)에서는 null 이다.
     */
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

    /**
     * JSON 컬럼에서 읽은 값은 {@code Double} 이라는 보장이 없다. {@code 1} 처럼 소수점이 없는 값은
     * {@code Integer} 로 돌아오므로 {@link Number} 로 받아 변환한다.
     */
    private static Double savedNumber(final Map<String, Object> settings, final String key, final Double catalogValue) {
        return saved(settings, key) instanceof Number number ? number.doubleValue() : catalogValue;
    }

    /**
     * 한쪽 축만 담긴 좌표는 쓰지 않는다. dx 만 살리고 dy 를 비우면 표지판이 문 위쪽 끝으로 튀어
     * 카탈로그 자리보다 더 엉뚱한 곳에 그려진다. 축이 하나라도 없으면 통째로 카탈로그로 돌아간다.
     */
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
