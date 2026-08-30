package umonaz.omnibus.ad.policy;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;
import umonaz.omnibus.door.domain.projection.DoorPosition;

/**
 * 새 전단지를 붙일 자리를 고른다.
 *
 * <p>좌표는 문 영역 기준 상대값(0.0~1.0, 좌상단 원점)이고 전단지 이미지의 좌상단 모서리를 가리킨다. 문의 실제
 * 픽셀 크기는 기기마다 다르므로 서버는 비율만 정하고 그리는 일은 클라이언트에 맡긴다.
 *
 * <p>전단지가 문 밖으로 걸치지 않도록 좌표 상한을 전단지 크기만큼 당긴다. 클라이언트가 쓰는 크기(문 너비의
 * 15%, 4:3 비율)와 같은 값을 써야 화면에서 잘리지 않는다. 값이 달라질 수 있어 설정으로 뺐다.
 *
 * <p>겹침은 「피하려고 시도」할 뿐 보장하지 않는다. 문이 이미 포스트잇과 전단지로 빽빽하면 빈 자리가 없을 수
 * 있고, 그때 부착 자체를 포기하면 미접속 상태인데 전단지가 늘지 않는다. 정해진 횟수만큼 다시 뽑아 보고
 * 안 되면 마지막 후보를 그대로 쓴다.
 */
@Component
public class DoorAdPlacementPolicy {

    private final double flyerWidth;
    private final double flyerHeight;
    private final double postitSize;
    private final int maxAttempts;
    private final RandomGenerator random;

    public DoorAdPlacementPolicy(
            @Value("${omnibus.ad.flyer-width-ratio:0.15}") final double flyerWidth,
            @Value("${omnibus.ad.flyer-aspect-ratio:1.3333}") final double flyerAspectRatio,
            @Value("${omnibus.ad.postit-size-ratio:0.18}") final double postitSize,
            @Value("${omnibus.ad.placement-max-attempts:20}") final int maxAttempts) {
        this.flyerWidth = flyerWidth;
        // 4:3 은 세로가 가로의 4/3 이라는 뜻이다. 문 자체의 가로세로 비를 서버가 모르므로 문 너비 기준으로만 잡는다.
        this.flyerHeight = flyerWidth * flyerAspectRatio;
        this.postitSize = postitSize;
        this.maxAttempts = Math.max(maxAttempts, 1);
        this.random = RandomGenerator.getDefault();
    }

    /**
     * 이미 차 있는 자리를 피해 좌표 하나를 고른다.
     *
     * @param occupiedFlyers 같은 문에 붙어 있는 전단지 좌표
     * @param occupiedPostits 같은 문에 붙어 있는 포스트잇 좌표
     */
    public AdPosition nextPosition(final List<DoorPosition> occupiedFlyers, final List<DoorPosition> occupiedPostits) {
        AdPosition candidate = null;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            candidate = randomPosition();
            if (!overlapsAny(candidate, occupiedFlyers, flyerWidth, flyerHeight)
                    && !overlapsAny(candidate, occupiedPostits, postitSize, postitSize)) {
                return candidate;
            }
        }
        return candidate;
    }

    /** 전단지 하나가 차지하는 폭. 방금 고른 자리를 다음 후보의 회피 대상에 넣을 때 쓴다. */
    public double flyerWidth() {
        return flyerWidth;
    }

    /** 전단지 하나가 차지하는 높이. */
    public double flyerHeight() {
        return flyerHeight;
    }

    private AdPosition randomPosition() {
        return AdPosition.of(randomWithin(flyerWidth), randomWithin(flyerHeight));
    }

    /**
     * 0 부터 (1 - 크기) 사이의 값 하나.
     *
     * <p>전단지가 문보다 크게 설정되면 범위가 음수가 되므로 0 으로 눌러 둔다. 그 경우 좌표는 항상 0 이고
     * 클라이언트가 잘라 그린다.
     */
    private double randomWithin(final double size) {
        double upperBound = 1.0 - size;
        return upperBound <= 0.0 ? 0.0 : random.nextDouble() * upperBound;
    }

    /** 후보 자리가 이미 놓인 것들 중 하나라도 겹치는지. 두 사각형이 가로·세로 모두 겹칠 때만 겹친 것으로 본다. */
    private boolean overlapsAny(
            final AdPosition candidate,
            final List<DoorPosition> occupied,
            final double occupiedWidth,
            final double occupiedHeight) {
        for (DoorPosition position : occupied) {
            boolean overlapsX =
                    candidate.getDx() < position.dx() + occupiedWidth && position.dx() < candidate.getDx() + flyerWidth;
            boolean overlapsY = candidate.getDy() < position.dy() + occupiedHeight
                    && position.dy() < candidate.getDy() + flyerHeight;
            if (overlapsX && overlapsY) {
                return true;
            }
        }
        return false;
    }

    /** 방금 고른 자리를 다음 후보가 피할 수 있도록 목록에 더한 새 목록을 만든다. */
    public List<DoorPosition> plus(
            final List<DoorPosition> occupied, final java.util.UUID doorId, final AdPosition position) {
        List<DoorPosition> next = new ArrayList<>(occupied);
        next.add(new DoorPosition(doorId, position.getDx(), position.getDy()));
        return next;
    }
}
