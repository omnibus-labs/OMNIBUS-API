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

    @JsonAnyGetter
    private final Map<String, Object> settings;

    @QueryProjection
    public RelationCurrentHandleResponse(final UUID id, final String imageUrl, final Map<String, Object> settings) {
        super(id, imageUrl);
        this.settings = Objects.isNull(settings) ? Collections.emptyMap() : settings;
    }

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
