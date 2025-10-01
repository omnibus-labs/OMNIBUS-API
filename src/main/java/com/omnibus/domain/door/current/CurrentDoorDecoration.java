package com.omnibus.domain.door.current;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.vo.CurrentHandleSettings;
import com.omnibus.domain.door.vo.CurrentPaintSettings;
import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handle_element_id", referencedColumnName = "door_element_id")
    private Handle handle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paint_element_id", referencedColumnName = "door_element_id")
    private Paint paint;
  
    @OneToMany(mappedBy = "currentDoorDecoration", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CurrentSign> signs = new ArrayList<>();
   
    @Embedded
    private CurrentPaintSettings currentPaintSettings;
    
    @Embedded
    private CurrentHandleSettings currentHandleSettings;
    
    public static CurrentDoorDecoration of(Handle handle, Door door, CurrentHandleSettings currentHandleSettings){
        return CurrentDoorDecoration.builder()
                                    .handle(handle)
                                    .currentHandleSettings(currentHandleSettings)
                                    .door(door)
                                    .build();

    }
}
