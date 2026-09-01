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
     * <p>장식·주인·이미지를 함께 읽지 않는다. 낙서 PNG 를 갈아 끼우는 경로가 쓰는 조회라 응답에 실리는
     * 값이 문의 낙서 URL 하나뿐이고, 그 조회에 문 그래프를 통째로 끌고 오면 저장 한 번이 조회 열 번이 된다.
     */
    public Door loadById(final UUID doorId);
}
