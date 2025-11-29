package umonaz.omnibus.door.rdb.entity.current;

import java.io.Serializable;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Embeddable
@Getter
@Builder
@EqualsAndHashCode
@ToString
public class CurrentSignId implements Serializable{

    @Column(name = "current_door_decoration", nullable = false)
    private UUID doorId;

    @Column(name = "sign_element_id", nullable = false)
    private UUID doorElementId;

    public static CurrentSignId of(final CurrentDoorDecoration currentDoorDecoration, final Sign sign){
        return CurrentSignId.builder()
                            .doorId(currentDoorDecoration.getId())
                            .doorElementId(sign.getId())
                            .build();
    }
}
