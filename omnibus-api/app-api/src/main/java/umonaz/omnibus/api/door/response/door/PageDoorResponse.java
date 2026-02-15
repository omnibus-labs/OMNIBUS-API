package umonaz.omnibus.api.door.response.door;

import java.util.List;

import org.springframework.data.domain.Page;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.door.domain.model.Door;

@Builder
@Getter
@RequiredArgsConstructor
public final class PageDoorResponse {
    private final List<DoorResponse> nodes;

    private final Pagination pagination;

    public static PageDoorResponse of(final Page<Door> resultPage){
        return PageDoorResponse.builder()
                               .nodes(resultPage.stream().map(DoorResponse::of).toList())
                               .pagination(Pagination.of(resultPage))
                               .build();
    }
}
