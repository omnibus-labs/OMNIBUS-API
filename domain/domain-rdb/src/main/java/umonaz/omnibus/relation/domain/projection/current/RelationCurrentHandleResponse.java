package umonaz.omnibus.relation.domain.projection.current;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.asset.domain.model.QAsset;
import umonaz.omnibus.decoration.domain.model.QHandle;
import umonaz.omnibus.door.domain.model.vo.QCurrentHandleSetting;

@Getter
public final class RelationCurrentHandleResponse extends RelationCurrentDecorationResponse {

    /**
     * 문 주인이 저장한 손잡이 layout(position/size). 카탈로그의 기본 좌표가 아니다.
     *
     * <p>손잡이는 문 주인이 옮길 수 있어 카탈로그 좌표와 저장 좌표가 갈린다. 인연 그리드는 My Door·피드와 같은 문을 그려야 하므로
     * {@code /api/mydoor}, {@code /api/door/by-user} 와 같은 저장값을 같은 이름으로 내려준다.
     *
     * <p>{@code @JsonAnyGetter} 로 펼쳐지므로 응답에는 {@code settings} 대신 {@code position}, {@code size} 가 그대로 올라온다.
     */
    @JsonAnyGetter
    private final Map<String, Object> settings;

    @QueryProjection
    public RelationCurrentHandleResponse(final UUID id, final String imageUrl, final Map<String, Object> settings) {
        super(id, imageUrl);
        this.settings = Objects.isNull(settings) ? Collections.emptyMap() : settings;
    }

    /**
     * @param qHandleVariantImage 페인트의 {@code handleColorName} 과 slot 이 같은 variant 의 이미지. 호출부가 그 조건으로 좁혀 조인해 넘긴다.
     *     맞는 variant 가 없으면 손잡이 기본 이미지로 돌아간다.
     */
    public static ConstructorExpression<RelationCurrentHandleResponse> of(
            final QHandle qHandle,
            final QAsset qHandleVariantImage,
            final QCurrentHandleSetting qCurrentHandleSetting) {
        return new QRelationCurrentHandleResponse(
                qHandle.id,
                qHandleVariantImage.fullURI.coalesce(qHandle.image.fullURI),
                qCurrentHandleSetting.settings);
    }
}
