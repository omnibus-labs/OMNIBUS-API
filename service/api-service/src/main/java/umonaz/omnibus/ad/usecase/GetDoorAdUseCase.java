package umonaz.omnibus.ad.usecase;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.port.in.GetDoorAdService;
import umonaz.omnibus.ad.port.out.DoorAdLoader;
import umonaz.omnibus.service.annotation.UseCase;

/**
 * 문에 붙어 있는 전단지 목록을 읽는다.
 *
 * <p>내 문과 남의 문을 구분하지 않는다. 전단지는 누구에게나 같은 자리에 같은 이미지로 보여야 하고, 삭제 권한도
 * 모든 로그인 사용자에게 열려 있다.
 */
@UseCase
@RequiredArgsConstructor
public class GetDoorAdUseCase implements GetDoorAdService {

    private final DoorAdLoader doorAdLoader;

    @Override
    @Transactional(readOnly = true)
    public List<DoorAd> findActiveByDoorId(final UUID doorId) {
        return doorAdLoader.loadActiveByDoorId(doorId);
    }
}
