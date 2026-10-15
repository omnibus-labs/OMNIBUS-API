package umonaz.omnibus.ad.port.out;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.projection.DoorAdAttachTarget;
import umonaz.omnibus.door.domain.projection.DoorPosition;

public interface DoorAdLoader {

    /** 전단지 단건 조회. 삭제된 것도 함께 읽는다. 이미 지워졌다는 사실을 「없음」과 구분해 응답해야 하기 때문이다. */
    public DoorAd loadById(final UUID doorAdId);

    /** 문에 붙어 있는 전단지 목록. 붙은 순서대로 준다. */
    public List<DoorAd> loadActiveByDoorId(final UUID doorId);

    /**
     * 전단지를 붙여야 할 문 목록.
     *
     * @param idleThreshold 이 시각보다 전에 접속한 문 주인이 대상이다
     * @param maxActivePerDoor 이미 이만큼 붙어 있는 문은 제외한다
     * @param limit 한 번에 가져올 문 수. 배치가 전체 사용자를 한꺼번에 메모리에 올리지 않도록 나눠 읽는다
     */
    public List<DoorAdAttachTarget> loadAttachTargets(
            final LocalDateTime idleThreshold, final int maxActivePerDoor, final int limit);

    /** 여러 문에 붙어 있는 전단지들의 좌표. 새 전단지 자리를 고를 때 겹침을 피하려고 읽는다. */
    public List<DoorPosition> loadActivePositionsByDoorIds(final List<UUID> doorIds);
}
