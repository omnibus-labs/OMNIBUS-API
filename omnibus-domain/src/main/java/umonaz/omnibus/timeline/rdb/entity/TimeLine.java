package umonaz.omnibus.timeline.rdb.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.assets.rdb.entity.Assets;
import umonaz.omnibus.basic.rdb.BasicTime;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "timeline", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Setter(AccessLevel.PUBLIC)
@Builder
@ToString(exclude = {"assets"})
public class TimeLine extends BasicTime{
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "timeline_id")
    private UUID id;

    private String date;

    private String keyword;

    private String content;

    @Column(name = "sort_order")
    private Long order;

    @OneToMany(mappedBy = "timeLine", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @BatchSize(size = 10)
    @Builder.Default
    private List<Assets> assets = new ArrayList<Assets>();

    @Column(name = "is_favorite", columnDefinition = "boolean default false")
    private Boolean isFavorite;

}
