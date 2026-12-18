package umonaz.omnibus.notification.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.notification.projection.DoorActivity;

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
