package umonaz.omnibus.ad.port.out;

import java.util.List;
import umonaz.omnibus.ad.domain.model.entity.AdImage;

public interface AdImageLoader {

    /**
     * 카탈로그에서 내려지지 않은 전단지 이미지 전체.
     *
     * <p>캠페인 게재 기간 판정은 읽어 온 뒤 도메인({@code AdImage#isSelectableAt})에서 한다. 배치 한 회차 안에서
     * 기준 시각이 하나여야 문마다 다른 시각으로 판정되는 일이 없다.
     */
    public List<AdImage> loadActive();
}
