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

    public DoorAd deleteAd(final UUID doorAdId, final UUID loginUserId, final DoorAdDeleteCommand command) {
        return deleteDoorAdService.delete(doorAdId, loginUserId, command.deleteSource());
    }
}
