package umonaz.omnibus.door.rdb.entity.decoration;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * 문 꾸미기 아이템
 */
@Entity
@Table(name = "door_decoration", schema = "omnibus")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@DiscriminatorColumn(name = "DOOR_ELEMENT_TYPE", discriminatorType = DiscriminatorType.STRING)
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@SuperBuilder(toBuilder = true)
@BatchSize(size = 10)
@Getter
public abstract class DoorDecoration extends BasicTime{

    @Id
    @Column(name = "door_element_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Setter(AccessLevel.PUBLIC)
    private String name;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assets_id", nullable = true, referencedColumnName = "assets_id", unique = false)
    private Assets image;

    @Setter(AccessLevel.PUBLIC)
    @Column(name = "is_paid", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isPaid;

    @Column(name = "door_element_type", insertable = false, updatable = false)
    private transient String doorElementType;

    @Setter(AccessLevel.PUBLIC)
    private Integer price;

    public DoorDecoration assignImage(Assets image){
        this.image = image;
        return this;
    }
}
