package umonaz.omnibus.ad.domain.model.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 문 영역 기준 전단지의 상대 좌표. 좌상단이 원점이고 값은 0.0~1.0 이다.
 *
 * <p>가리키는 지점은 전단지 이미지의 <b>좌상단 모서리</b>다. 포스트잇의 {@code Position} 과 같은 형태지만
 * 다른 애그리거트라 타입을 따로 둔다. 전단지는 크기가 카탈로그 한 종으로 고정이고 포스트잇은 그렇지 않아,
 * 겹침 판정에서 두 값이 같은 의미가 아니다.
 *
 * <p>서버가 생성해 저장하며 삭제될 때까지 바뀌지 않는다. MyDoor 와 Feed 가 같은 좌표를 받아 같은 자리에 그린다.
 */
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
