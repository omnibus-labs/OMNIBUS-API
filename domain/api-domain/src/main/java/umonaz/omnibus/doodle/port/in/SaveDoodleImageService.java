package umonaz.omnibus.doodle.port.in;

import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.doodle.domain.command.DoodleImageCommand;

public interface SaveDoodleImageService {

    /**
     * 문의 낙서를 이 PNG 로 바꾸고, 새로 저장된 자산을 돌려준다.
     *
     * <p>피드(남의 문)와 MY DOOR(내 문)가 같은 자리를 지나간다. 두 경로가 하는 일이 「기존 낙서를 새
     * PNG 로 통째로 교체한다」로 같아서, 나누어 두면 한쪽만 고치는 실수가 생긴다. 다른 것은 문을 어떻게
     * 고르느냐뿐이라 그 판단은 호출부에 둔다.
     *
     * @return 새로 저장된 낙서 자산. 응답에 실리는 URL 은 이 자산의 {@code fullURI} 다.
     */
    Asset execute(final DoodleImageCommand doodleImageCommand);
}
