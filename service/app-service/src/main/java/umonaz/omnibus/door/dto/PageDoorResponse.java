package umonaz.omnibus.door.dto;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.door.domain.model.Door;

@Builder
@Getter
@RequiredArgsConstructor
public final class PageDoorResponse {
    private final List<DoorResponse> nodes;

    private final Pagination pagination;

    public static PageDoorResponse of(final Page<Door> resultPage, final Set<UUID> inyeonOwnerIds) {
        return PageDoorResponse.builder()
                .nodes(resultPage.stream()
                        .filter(door -> Objects.nonNull(door.getUser()))
                        .map(door -> DoorResponse.ofUniverse(
                                door, inyeonOwnerIds.contains(door.getUser().getId())))
                        .toList())
                .pagination(Pagination.of(resultPage))
                .build();
    }
}
