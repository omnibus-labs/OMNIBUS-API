package umonaz.omnibus.api.relation.response;

import java.util.List;

import org.springframework.data.domain.Page;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.relation.domain.projection.relation.RelationTargetUserResponse;

@Getter
@RequiredArgsConstructor
@Builder
public final class RelationTargetUsersResponse {

    @JsonProperty("target_users")
    private final List<RelationTargetUserResponse> targetUserResponses;

    private final Pagination pagination;

    public static RelationTargetUsersResponse of(Page<RelationTargetUserResponse> pageRelationResponses){
        return RelationTargetUsersResponse.builder()
                                          .targetUserResponses(pageRelationResponses.getContent())
                                          .pagination(Pagination.of(pageRelationResponses))
                                          .build();
    }
}
