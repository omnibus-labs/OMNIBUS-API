package umonaz.omnibus.door.port.out;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.constant.DoorSortBy;

public interface DoorLoader {

    public Page<Door> loadWithPageAndSort(Pageable pageable, DoorSortBy doorSortBy);

    /**
     * 문 한 장만 읽는다. 없으면 {@link umonaz.omnibus.door.exception.DoorNotFoundException} 을 던진다.
     *
     * <p>낙서 자산만 함께 읽는다. 낙서 PNG 를 갈아 끼우는 경로가 쓰는 조회라, 응답에 실리는 값이 새
     * 낙서 URL 하나뿐이고 이전 자산은 회수 판단에 필요하다. 장식·주인까지 끌고 오면 저장 한 번이
     * 조회 열 번이 된다.
     */
    public Door loadById(final UUID doorId);
}
