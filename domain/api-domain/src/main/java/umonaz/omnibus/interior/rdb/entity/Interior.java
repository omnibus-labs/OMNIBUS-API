package umonaz.omnibus.interior.rdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.basic.rdb.BasicTime;

@Entity
@Table(schema = "omnibus", name = "interior")
@DiscriminatorColumn(name = "INTERIOR_TYPE", discriminatorType = DiscriminatorType.STRING)
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@BatchSize(size = 10)
@Setter(AccessLevel.PUBLIC)
@Getter
public abstract class Interior extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "interior_id")
    private UUID id;

    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "image_id", referencedColumnName = "asset_id", nullable = false)
    private Asset image;

    @Column(name = "is_paid", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isPaid;

    @Column(name = "interior_type", insertable = false, updatable = false)
    @Transient
    private transient String interioirType;

    @Column(name = "price")
    private Integer price;

    /** 꾸미기 탭에 늘어놓는 순서. 조회 순서는 보장되지 않아 목록 조회가 이 값으로 정렬한다. */
    @Column(name = "display_order")
    private Integer displayOrder;

    public Interior assignImage(final Asset image) {
        this.image = image;
        return this;
    }
}
