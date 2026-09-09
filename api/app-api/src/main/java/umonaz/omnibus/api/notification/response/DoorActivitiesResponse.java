package umonaz.omnibus.api.notification.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.notification.projection.DoorActivity;

/**
 * 문 활동 알림 목록 응답.
 *
 * <p>인연 요청 목록({@code RelationRequestsResponse})과 같은 모양이다 — 목록 + {@code pagination}, 그리고
 * 뱃지에 쓰는 {@code unreadCount} 를 {@code pagination} 안에 함께 싣는다. {@code totalElements} 는 목록
 * 전체 건수라 미읽음 수로 바꿔 쓸 수 없다. 바꾸면 페이지 수와 어긋난다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class DoorActivitiesResponse {

    @JsonProperty("activities")
    private final List<DoorActivityResponse> activities;

    private final Pagination pagination;

    public static DoorActivitiesResponse of(final Page<DoorActivity> activities, final long unreadCount) {
        return DoorActivitiesResponse.builder()
                .activities(activities.getContent().stream()
                        .map(DoorActivityResponse::of)
                        .toList())
                .pagination(Pagination.of(activities, unreadCount))
                .build();
    }
}
