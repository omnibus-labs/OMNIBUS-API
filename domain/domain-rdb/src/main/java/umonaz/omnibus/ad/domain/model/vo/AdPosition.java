package umonaz.omnibus.ad.domain.model.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@Builder
@EqualsAndHashCode
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AdPosition {

    @Column(name = "dx", nullable = false)
    private Double dx;

    @Column(name = "dy", nullable = false)
    private Double dy;

    public static AdPosition of(final double dx, final double dy) {
        return AdPosition.builder().dx(dx).dy(dy).build();
    }
}
