package umonaz.omnibus.ad.facade;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.port.in.DeleteDoorAdService;
import umonaz.omnibus.ad.port.in.GetDoorAdService;

@Component
@RequiredArgsConstructor
public class DoorAdFacade {

    private final GetDoorAdService getDoorAdService;
    private final DeleteDoorAdService deleteDoorAdService;

    /**
     * 문에 붙어 있는 전단지 목록.
     *
     * <p>문 조회 응답의 {@code ads[]} 를 채운다. 별도 API 로 열지 않는 것은 클라이언트가 문을 그릴 때 항상 같이
     * 필요한 값이라, 나눠 두면 화면 한 장에 왕복이 두 번 생기기 때문이다.
     */
    public List<DoorAd> findActiveAds(final UUID doorId) {
        return getDoorAdService.findActiveByDoorId(doorId);
    }

    /**
     * 전단지를 지운다.
     *
     * <p>명령을 풀지 않고 그대로 넘긴다. 예전에는 {@code deleteSource} 하나만 꺼내 넘겼고, 그래서 함께 온
     * {@code rewardedAdCompleted} 가 여기서 조용히 사라졌다. 보상형 광고 검증(SSV)이 붙으면서 넘겨야 할
     * 값이 하나 더 늘었으므로, 같은 일이 반복되지 않도록 통째로 전달한다.
     */
    public DoorAd deleteAd(final UUID doorAdId, final UUID loginUserId, final DoorAdDeleteCommand command) {
        return deleteDoorAdService.delete(doorAdId, loginUserId, command);
    }
}
