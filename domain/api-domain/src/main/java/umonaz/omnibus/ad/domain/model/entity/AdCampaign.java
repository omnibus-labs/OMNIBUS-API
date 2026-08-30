package umonaz.omnibus.ad.domain.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.basic.rdb.BasicTime;

/**
 * 광고주 단위의 캠페인. 예산·가중치·게재 기간이 여기 붙는다.
 *
 * <p>1차에서는 한 행도 만들지 않는다. 운영자 테스트 이미지는 캠페인 없이 {@link AdImage} 로만 존재한다.
 * 유료 광고가 들어올 때 스키마와 조회 경로를 다시 설계하지 않으려고 미리 자리를 잡아 둔 것이다.
 *
 * <p>{@link #weight} 는 {@link AdImage#getWeight()} 와 곱해져 뽑힐 확률이 된다. 값이 모두 1 이면 균등 무작위다.
 */
@Entity
@Table(name = "ad_campaign", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 10)
@Builder(toBuilder = true)
public class AdCampaign extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ad_campaign_id")
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /** 집행 예산(원). 소진 판정은 정산 기능이 생길 때 붙는다. 1차는 기록만 한다. */
    @Column(name = "budget")
    private Long budget;

    /** 노출 가중치. 클수록 자주 뽑힌다. */
    @Column(name = "weight", nullable = false)
    @Builder.Default
    private Integer weight = 1;

    /** 게재 시작. 비어 있으면 시작 제한이 없다. */
    @Column(name = "active_from")
    private LocalDateTime activeFrom;

    /** 게재 종료. 비어 있으면 종료 제한이 없다. */
    @Column(name = "active_to")
    private LocalDateTime activeTo;

    /** 주어진 시각에 게재 기간 안인지. 기간이 비어 있는 쪽은 제한 없음으로 본다. */
    public boolean isRunningAt(final LocalDateTime at) {
        return (Objects.isNull(activeFrom) || !at.isBefore(activeFrom))
                && (Objects.isNull(activeTo) || at.isBefore(activeTo));
    }
}
