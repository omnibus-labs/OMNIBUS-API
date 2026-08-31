package umonaz.omnibus.asset.port.in;

import java.util.UUID;
import umonaz.omnibus.asset.domain.model.Asset;

public interface ReleaseAssetService {

    /**
     * 연결이 끊긴 자산을 회수한다.
     *
     * <p>회수 대상이 아니면 아무 일도 하지 않는다. 호출부가 「끊었다」는 사실만 알려 주면 되고, 지울지 말지는 이 서비스가 판단한다.
     *
     * @param asset 방금 연결이 끊긴 자산. {@code null} 이면 끊을 것이 없었다는 뜻이라 그대로 넘어간다.
     * @param ownerId 자산을 끊은 사용자
     */
    void execute(final Asset asset, final UUID ownerId);
}
