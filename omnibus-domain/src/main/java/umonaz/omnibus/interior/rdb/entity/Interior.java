package umonaz.omnibus.interior.rdb.entity;

import java.util.UUID;

import org.hibernate.annotations.BatchSize;

import umonaz.omnibus.assets.rdb.entity.Assets;
import umonaz.omnibus.basic.rdb.BasicTime;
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
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(schema = "omnibus", name = "interior")
@DiscriminatorColumn(name = "interioir_type", discriminatorType = DiscriminatorType.STRING)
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
    @JoinColumn(name = "interior_main_image", referencedColumnName = "assets_id" ,nullable = false)
    private Assets image;

    @Column(name = "is_paid", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isPaid;

    @Column(name = "interior_type", insertable = false, updatable = false)
    @Transient
    private transient String interioirType;

    @Column(name = "price")
    private Integer price;
    
    public Interior setRelationShip(final Assets image){
        this.image = image;
        return this;
    }
}
