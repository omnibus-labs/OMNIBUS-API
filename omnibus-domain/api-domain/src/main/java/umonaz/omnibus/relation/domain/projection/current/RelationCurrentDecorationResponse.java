package umonaz.omnibus.relation.domain.projection.current;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.querydsl.core.annotations.QueryProjection;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;

@Getter
public abstract class RelationCurrentDecorationResponse {

    private final String id;

    private final String imageUrl;

    @QueryProjection
    public RelationCurrentDecorationResponse(final UUID id, final String imageUrl) {
        this.id = Objects.isNull(id) ? null : id.toString();
        this.imageUrl = Objects.isNull(imageUrl) ? null : imageUrl;
    }

    @JsonIgnore
    public Boolean isNull() {
        return Objects.isNull(id);
    }
}
