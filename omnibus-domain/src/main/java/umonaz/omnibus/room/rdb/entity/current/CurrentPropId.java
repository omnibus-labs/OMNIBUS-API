package umonaz.omnibus.room.rdb.entity.current;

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
import umonaz.omnibus.interior.rdb.entity.Prop;

@Embeddable
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Getter
@ToString
@EqualsAndHashCode(of = {"roomId", "propId"})
public class CurrentPropId implements Serializable{

    @Column(name = "current_interior_id", nullable = false)
    private UUID roomId;

    @Column(name = "prop_id", nullable = false)
    private UUID propId;

    public static CurrentPropId of(CurrentInterior currentInterior, Prop prop){
        return CurrentPropId.builder()
                            .roomId(currentInterior.getId())
                            .propId(prop.getId())
                            .build();
    }
}
