package umonaz.omnibus.room.rdb.entity.current;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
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
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.room.rdb.core.vo.CurrentFloorSetting;
import umonaz.omnibus.room.rdb.core.vo.CurrentWallSetting;
import umonaz.omnibus.room.rdb.entity.Room;

@Entity
@Table(name = "current_interior", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Builder(toBuilder = true)
@Getter
@BatchSize(size = 10)
/**
 * 현재 방 내부 장식 엔티티
 */
public class CurrentInterior extends BasicTime {

    @Id
    @Column(name = "current_interior_id")
    private UUID id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_interior_id", referencedColumnName = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wall_id", referencedColumnName = "interior_id", nullable = true)
    private Wall wall;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "floor_id", referencedColumnName = "interior_id", nullable = true)
    private Floor floor;

    @OneToMany(mappedBy = "currentInterior", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 10)
    @Builder.Default
    private List<CurrentProp> currentProps = new ArrayList<CurrentProp>();

    @Embedded
    private CurrentWallSetting currentWallSetting;

    @Embedded
    private CurrentFloorSetting currentFloorSetting;

    public CurrentInterior setRelationShip(final Wall wall, final CurrentWallSetting currentWallSetting) {
        this.wall = wall;
        this.currentWallSetting = currentWallSetting;
        return this;
    }

    public CurrentInterior setRelationShip(final Floor floor, final CurrentFloorSetting currentFloorSetting) {
        this.floor = floor;
        this.currentFloorSetting = currentFloorSetting;
        return this;
    }

    public CurrentInterior setRelationShip(final List<CurrentProp> currentProps) {
        currentProps.forEach(cp -> cp.setCurrentInterior(this));
        this.currentProps.clear();
        this.currentProps.addAll(currentProps);
        return this;
    }
}
