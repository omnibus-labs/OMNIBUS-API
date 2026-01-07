package umonaz.omnibus.door.rdb.entity.current;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;

import umonaz.omnibus.door.rdb.core.vo.door.CurrentHandleSetting;
import umonaz.omnibus.door.rdb.core.vo.door.CurrentPaintSetting;
import umonaz.omnibus.door.rdb.entity.Door;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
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
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "current_door_decoration", schema = "omnibus")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
@BatchSize(size = 10)
@Getter
public class CurrentDoorDecoration {
    @Id
    @Column(name = "current_door_decoration")
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name ="current_door_decoration", referencedColumnName = "door_id", nullable = false)
    @MapsId
    @Setter(AccessLevel.PUBLIC)
    private Door door;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handle_element_id", referencedColumnName = "door_element_id")
    private Handle handle;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paint_element_id", referencedColumnName = "door_element_id")
    private Paint paint;

    @Setter
    @OneToMany(mappedBy = "currentDoorDecoration", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 10)
    @Builder.Default
    private List<CurrentSign> signs = new ArrayList<>();
   
    @Setter
    @Embedded
    private CurrentPaintSetting currentPaintSettings;
    
    @Setter
    @Embedded
    private CurrentHandleSetting currentHandleSettings;
    
    public static CurrentDoorDecoration of(Handle handle, Door door, CurrentHandleSetting currentHandleSettings){
        return CurrentDoorDecoration.builder()
                                    .handle(handle)
                                    .currentHandleSettings(currentHandleSettings)
                                    .door(door)
                                    .build();

    }
}
