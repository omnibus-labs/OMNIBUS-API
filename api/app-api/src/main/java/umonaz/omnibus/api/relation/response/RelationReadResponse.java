package umonaz.omnibus.api.relation.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.relation.domain.model.Relation;

@Getter
@RequiredArgsConstructor
@Builder
public final class RelationReadResponse {

    private final String relationId;

    // 확인 여부와 확인 시각은 같은 값에서 나온다. (readAt 이 없으면 미확인)
    @JsonProperty("isRead")
    private final boolean read;

    private final String readAt;

    public static RelationReadResponse of(final Relation relation) {
        return RelationReadResponse.builder()
                .relationId(relation.getId().toString())
                .read(relation.isRead())
                .readAt(
                        relation.getReadAt() == null
                                ? null
                                : relation.getReadAt().toString())
                .build();
    }
}
