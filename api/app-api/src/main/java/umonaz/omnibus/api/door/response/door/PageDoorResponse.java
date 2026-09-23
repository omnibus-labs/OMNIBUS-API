package umonaz.omnibus.api.door.response.door;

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

    /**
     * 주인이 없는 문(고아 문)은 노드에서 뺀다. 주인 이름·인연 여부를 그릴 수 없고, 한 건 때문에 페이지 전체가 500 이 되면 안 된다. 목록 조회가
     * 이미 걸러 내므로 여기서 빠지는 문은 원래 없다.
     *
     * @param inyeonOwnerIds 뷰어와 인연인 문 주인들의 id. 문마다 관계를 묻지 않도록 페이지 단위로 한 번에 조회해 넘긴다.
     */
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
