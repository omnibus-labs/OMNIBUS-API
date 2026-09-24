package umonaz.omnibus.ad.port.in;

import java.util.UUID;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;

public interface DeleteDoorAdService {

    /**
     * 전단지를 지운다.
     *
     * <p>명령을 통째로 받는다. 예전에는 {@code deleteSource} 하나만 풀어서 넘겼는데, 그 탓에 함께 온
     * {@code rewardedAdCompleted} 가 파사드에서 조용히 버려지고 있었다. 필드가 늘 때마다 인자를 늘리면
     * 같은 일이 반복되므로, 요청에 담긴 것을 그대로 전달한다.
     */
    public DoorAd delete(final UUID doorAdId, final UUID loginUserId, final DoorAdDeleteCommand command);
}
