package umonaz.omnibus.api.relation.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequesterReponse;

@Getter
@RequiredArgsConstructor
@Builder
public final class RelationRequestsResponse {

    @JsonProperty("requests")
    private final List<RelationRequesterReponse> relationReponses;

    private final Pagination pagination;

    /**
     * totalElements 는 기존과 같은 전체 대기중 건수(목록 표시용)이고, unreadCount 는 그중 미확인 건수(뱃지용)다.
     * totalElements 를 미확인 기준으로 바꾸면 목록·페이지네이션과 어긋나므로 필드를 나눈다.
     */
    public static RelationRequestsResponse of(
            final Page<RelationRequesterReponse> pageRelationResponses, final long unreadCount) {
        return RelationRequestsResponse.builder()
                .relationReponses(pageRelationResponses.getContent())
                .pagination(Pagination.of(pageRelationResponses, unreadCount))
                .build();
    }
}
