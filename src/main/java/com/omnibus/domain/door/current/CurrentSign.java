package com.omnibus.domain.door.current;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.domain.Persistable;
import org.springframework.lang.Nullable;
import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.door.vo.CurrentSignSettings;
import com.omnibus.domain.door_decoration.Sign;
import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "current_sign",
    schema = "omnibus",
    uniqueConstraints = 
    @UniqueConstraint(name = "current_sign_composite_key", 
    columnNames = {
        "current_door_decoration", "sign_element_id"
    })
)
@NoArgsConstructor(access =  AccessLevel.PROTECTED)
@AllArgsConstructor(access =  AccessLevel.PUBLIC)
@Builder(toBuilder = true)
@Getter
@Access(AccessType.FIELD)
public class CurrentSign extends BasicTime implements Persistable<CurrentSignId>{

    @EmbeddedId
    private CurrentSignId currentSignId;

    @MapsId(value = "doorId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name ="current_door_decoration", referencedColumnName = "current_door_decoration", nullable = false)
    private CurrentDoorDecoration currentDoorDecoration;

    @MapsId(value = "doorElementId")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sign_element_id", referencedColumnName = "door_element_id")
    private Sign sign;

    @Embedded
    private CurrentSignSettings currentSignSetting;

    @Override
    @Nullable
    public CurrentSignId getId() {
        return this.currentSignId;
    }

    @Override
    public boolean isNew() {
        return Objects.isNull(super.getCreatedAt());
    }

    public static CurrentSign of(final Sign sign, final CurrentDoorDecoration currentDoorDecoration,final CurrentSignSettings currentSignSetting){
        return CurrentSign.builder()
                          .currentSignId(CurrentSignId.of(currentDoorDecoration, sign))
                          .sign(sign)
                          .currentDoorDecoration(currentDoorDecoration)
                          .currentSignSetting(currentSignSetting.of(sign))
                          .build();
    }

}
