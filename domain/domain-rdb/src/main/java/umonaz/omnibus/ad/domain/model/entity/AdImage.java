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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ad_campaign_id", referencedColumnName = "ad_campaign_id")
    private AdCampaign campaign;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "image_id", referencedColumnName = "asset_id", nullable = false)
    private Asset image;

    @Column(name = "link_url", length = 500)
    private String linkUrl;

    @Column(name = "weight", nullable = false)
    @Builder.Default
    private Integer weight = 1;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    public boolean isSelectableAt(final LocalDateTime at) {
        return Boolean.TRUE.equals(active) && (Objects.isNull(campaign) || campaign.isRunningAt(at));
    }

    public int selectionWeight() {
        int imageWeight = Objects.isNull(weight) ? 1 : Math.max(weight, 0);
        int campaignWeight = Objects.isNull(campaign) || Objects.isNull(campaign.getWeight())
                ? 1
                : Math.max(campaign.getWeight(), 0);
        return imageWeight * campaignWeight;
    }

    public String imageUrl() {
        return Objects.isNull(image) ? null : image.getFullURI();
    }
}
