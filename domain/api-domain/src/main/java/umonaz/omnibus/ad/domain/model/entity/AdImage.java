package umonaz.omnibus.ad.domain.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.basic.rdb.BasicTime;

/**
 * 문에 붙일 수 있는 전단지 이미지 한 종.
 *
 * <p>이미지 파일과 URL 은 {@link Asset} 이 이미 관리하므로 URL 을 여기에 복제하지 않는다. 시드가 넣은 서비스 공용
 * 자산이라 업로더가 없다.
 *
 * <p>같은 이미지가 한 문에 여러 장 붙을 수 있다. 카탈로그 한 종이 곧 한 장이 아니라, 붙을 때마다 별개의
 * {@link DoorAd} 가 생긴다.
 *
 * <p>카탈로그에서 내릴 때는 {@link #active} 를 끈다. 행을 지우면 이미 붙어 있는 전단지의 외래 키가 끊겨
 * 문 조회가 통째로 깨진다.
 */
@Entity
@Table(name = "ad_image", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 10)
@Builder(toBuilder = true)
public class AdImage extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ad_image_id")
    private UUID id;

    /** 소속 캠페인. 운영자가 직접 넣은 이미지는 캠페인이 없다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ad_campaign_id", referencedColumnName = "ad_campaign_id")
    private AdCampaign campaign;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "image_id", referencedColumnName = "asset_id", nullable = false)
    private Asset image;

    /** 전단지를 눌렀을 때 열 링크. 테스트용 이미지는 비어 있을 수 있다. */
    @Column(name = "link_url", length = 500)
    private String linkUrl;

    /** 노출 가중치. 클수록 자주 뽑힌다. 1차는 전부 1 이라 균등하다. */
    @Column(name = "weight", nullable = false)
    @Builder.Default
    private Integer weight = 1;

    /** 카탈로그 노출 스위치. 끄면 새로 붙지 않지만 이미 붙은 전단지는 그대로 남는다. */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * 주어진 시각에 뽑힐 수 있는 이미지인지.
     *
     * <p>캠페인이 없는 이미지(운영자 테스트용)는 기간 제한을 받지 않는다.
     */
    public boolean isSelectableAt(final LocalDateTime at) {
        return Boolean.TRUE.equals(active) && (Objects.isNull(campaign) || campaign.isRunningAt(at));
    }

    /**
     * 뽑기 가중치. 캠페인이 있으면 캠페인 가중치와 곱한다.
     *
     * <p>1차는 캠페인이 없고 이미지 가중치가 모두 1 이라 값이 전부 같아 균등 무작위가 된다. 유료 광고가
     * 들어오면 이 값만 달라지고 뽑는 코드는 그대로다.
     */
    public int selectionWeight() {
        int imageWeight = Objects.isNull(weight) ? 1 : Math.max(weight, 0);
        int campaignWeight = Objects.isNull(campaign) || Objects.isNull(campaign.getWeight())
                ? 1
                : Math.max(campaign.getWeight(), 0);
        return imageWeight * campaignWeight;
    }

    /** 클라이언트에 내려줄 이미지 URL. */
    public String imageUrl() {
        return Objects.isNull(image) ? null : image.getFullURI();
    }
}
