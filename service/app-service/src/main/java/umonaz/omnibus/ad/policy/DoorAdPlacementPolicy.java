package umonaz.omnibus.ad.policy;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;
import umonaz.omnibus.door.domain.projection.DoorPosition;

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
        this.flyerHeight = flyerWidth * flyerAspectRatio;
        this.postitSize = postitSize;
        this.maxAttempts = Math.max(maxAttempts, 1);
        this.random = RandomGenerator.getDefault();
    }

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

    public double flyerWidth() {
        return flyerWidth;
    }

    public double flyerHeight() {
        return flyerHeight;
    }

    private AdPosition randomPosition() {
        return AdPosition.of(randomWithin(flyerWidth), randomWithin(flyerHeight));
    }

    private double randomWithin(final double size) {
        double upperBound = 1.0 - size;
        return upperBound <= 0.0 ? 0.0 : random.nextDouble() * upperBound;
    }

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

    public List<DoorPosition> plus(
            final List<DoorPosition> occupied, final java.util.UUID doorId, final AdPosition position) {
        List<DoorPosition> next = new ArrayList<>(occupied);
        next.add(new DoorPosition(doorId, position.getDx(), position.getDy()));
        return next;
    }
}
