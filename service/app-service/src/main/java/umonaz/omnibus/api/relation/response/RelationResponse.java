package umonaz.omnibus.api.relation.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.utils.KstTime;

@Getter
@RequiredArgsConstructor
@Builder
public final class RelationResponse {

    @JsonProperty("id")
    private final String relationId;

    private final String requesterId;

    private final String targetId;

    @JsonProperty("relation")
    private final String relationName;

    private final String status;

    private final String requestedAt;

    public static RelationResponse of(final Relation relation) {
        return RelationResponse.builder()
                .relationId(relation.getId().toString())
                .requesterId(relation.getUser().getId().toString())
                .targetId(relation.getRelationUser().getId().toString())
                .relationName(relation.getRelationName())
                .status(relation.getStatus().getDescription())
                .requestedAt(KstTime.iso(relation.getCreatedAt()))
                .build();
    }
}
