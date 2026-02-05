package umonaz.omnibus.door.rdb.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;

import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.door.rdb.entity.current.CurrentDoorDecoration;
import umonaz.omnibus.postits.domain.model.entity.Postit;
import umonaz.omnibus.users.domain.model.entity.Users;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "door", schema = "omnibus")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@EqualsAndHashCode(of = "id", callSuper = false)
@Builder(toBuilder = true)
@Getter
@BatchSize(size = 10)
/**
 * 문 엔티티
 */
public class Door extends BasicTime{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "door_id")
    private UUID id;

    //양방향
    @Setter(AccessLevel.PUBLIC)
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "door")
    private Users user;

    //양방향
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "ownerDoor", cascade = CascadeType.ALL)
    @Builder.Default
    @BatchSize(size = 20)
    private List<Postit> postits = new ArrayList<Postit>();

    //양방향
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "ownerDoor", cascade = CascadeType.ALL)
    @Builder.Default
    @BatchSize(size = 20)
    private List<Doodles> doodles = new ArrayList<Doodles>();

    //decoration
    @OneToOne(mappedBy = "door", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private CurrentDoorDecoration currentDoorDecoration;

    @Column(name = "is_inyeon", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean isInyeon = false;

    @Column(name ="eraser_count", columnDefinition = "INTEGER DEFAULT 3")
    @Builder.Default
    private Integer eraserCount = 3;

    public Door setRelationShip(final Postit postits){
        this.postits.add(postits);
        postits.setOwnerDoor(this);
        return this;
    }

    public Door setRelationShip(final Doodles doodle){
        this.doodles.add(doodle);
        doodle.setOwnerDoor(this);
        return this;
    }

    public Door setRelationShip(final List<Doodles> doodles){
        this.doodles.addAll(doodles);
        doodles.forEach(doodle -> doodle.setOwnerDoor(this));
        return this;
    }

    public Door setRelationShip(final CurrentDoorDecoration currentDoorDecoration){
        this.currentDoorDecoration = currentDoorDecoration;
        this.currentDoorDecoration.setDoor(this);
        return this;
    }
}
