package umonaz.omnibus.place.port.out;

import java.util.List;
import java.util.Optional;
import umonaz.omnibus.place.projection.PlaceView;

/**
 * 빈소 검색 결과 보관.
 *
 * <p>카카오 로컬 API 는 하루 호출 수가 정해져 있다. 그런데 이 화면에서 사람들이 치는 말은 크게 겹친다 — 대형 병원 이름과 시/도 이름이
 * 대부분이고, 장례식장 목록은 하루에도 거의 바뀌지 않는다. 같은 답을 같은 날 수십 번 받아 오는 것이 아깝다.
 *
 * <p>「없음」도 함께 보관한다. 오타나 엉뚱한 검색어가 반복될 때도 카카오까지 가지 않게 하기 위해서다. 저장할 것이 빈 목록이라 비용도 거의 없다.
 *
 * <p>호출량 제한을 대신하지 않는다. 제한은 사람이 서버를 얼마나 부를 수 있는지를 정하고, 이 보관은 서버가 카카오를 얼마나 부르는지를 줄인다.
 */
public interface PlaceSearchCache {

    /**
     * 보관해 둔 결과.
     *
     * @return 보관한 적이 없으면 {@link Optional#empty()}. 「찾았는데 없더라」는 빈 목록을 담아 돌려준다
     */
    Optional<List<PlaceView>> find(String query);

    void put(String query, List<PlaceView> places);
}
