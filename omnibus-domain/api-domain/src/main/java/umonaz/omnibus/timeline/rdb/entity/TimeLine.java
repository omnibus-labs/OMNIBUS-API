package umonaz.omnibus.timeline.rdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.basic.rdb.BasicTime;

@Entity
@Table(name = "timeline", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Setter(AccessLevel.PUBLIC)
@Builder
@ToString(exclude = {"images"})
public class TimeLine extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "timeline_id")
    private UUID id;

    private String date;

    private String keyword;

    private String content;

    @Column(name = "sort_order")
    private Long order;

    @ManyToMany(fetch = FetchType.EAGER)
    @BatchSize(size = 10)
    @Builder.Default
    @JoinTable(
            name = "timeline_image_map",
            schema = "omnibus",
            joinColumns = @JoinColumn(name = "timeline_id", referencedColumnName = "timeline_id", nullable = false),
            inverseJoinColumns = @JoinColumn(name = "asset_id", referencedColumnName = "asset_id", nullable = false))
    private List<Asset> images = new ArrayList<Asset>();

    @Column(name = "is_favorite", columnDefinition = "boolean default false")
    @Builder.Default
    private Boolean isFavorite = false;

    public TimeLine attachAssets(final List<Asset> assets) {
        this.images.clear();
        this.images.addAll(assets);
        return this;
    }
}
