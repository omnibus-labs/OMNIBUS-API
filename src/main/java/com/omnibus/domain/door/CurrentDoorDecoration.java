package com.omnibus.domain.door;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;

import com.omnibus.domain.door.vo.CurrentHandleSettings;
import com.omnibus.domain.door.vo.CurrentPaintSettings;
import com.omnibus.domain.door.vo.CurrentSignSettings;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapsId;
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
@Setter(AccessLevel.PUBLIC)
@BatchSize(size = 10)
@Getter
public class CurrentDoorDecoration {
    @Id
    @Column(name = "current_door_decoration")
    private UUID id;

    @OneToOne
    @JoinColumn(name ="current_door_decoration", referencedColumnName = "door_id", nullable = false)
    @MapsId
    private Door door;

    @ManyToOne
    @JoinColumn(name = "handle_element_id", referencedColumnName = "door_element_id")
    private Handle handle;

    @ManyToOne
    @JoinColumn(name = "paint_element_id", referencedColumnName = "door_element_id")
    private Paint paint;
  
    @ElementCollection
    @CollectionTable(name = "current_sign_settings", joinColumns = @JoinColumn(name = "current_door_decoration",referencedColumnName = "current_door_decoration"))
    @MapKeyColumn(name = "sign_element_id")
    @Builder.Default
    Map<UUID, CurrentSignSettings> sign = new HashMap<>();
   
    @Embedded
    private CurrentPaintSettings currentPaintSettings;
    
    @Embedded
    private CurrentHandleSettings currentHandleSettings;
}
