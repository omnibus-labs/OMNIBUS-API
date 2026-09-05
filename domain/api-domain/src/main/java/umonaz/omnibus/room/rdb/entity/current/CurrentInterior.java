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

    /**
     * 방에 놓인 소품을 받은 목록 그대로 갈아 끼운다. 목록에 없는 소품은 고아 제거로 지워진다.
     *
     * <p>예전에는 {@code addAll} 만 했다. 그래서 소품을 치운 요청이 「남은 소품을 다시 붙이는」 요청이 되어, 치운 소품이
     * 방에 그대로 남았다. 저장은 200 으로 끝나 사용자에게는 삭제가 먹지 않는 것으로만 보였다.
     *
     * <p>컬렉션을 새 인스턴스로 갈아 끼우지 않고 지금 것을 비웠다 채운다. 고아 제거가 걸린 컬렉션은 참조를 바꾸는 순간
     * 하이버네이트가 변경 추적을 잃는다. 남을 소품은 호출부가 방에서 꺼내 온 그 인스턴스를 그대로 넘기므로, 플러시 때
     * 비교되는 것은 지워진 행뿐이고 남은 행은 다시 넣었다 빼는 일 없이 그대로 있는다.
     */
    public CurrentInterior setRelationShip(final List<CurrentProp> currentProps) {
        currentProps.forEach(cp -> cp.setCurrentInterior(this));
        this.currentProps.clear();
        this.currentProps.addAll(currentProps);
        return this;
    }
}
