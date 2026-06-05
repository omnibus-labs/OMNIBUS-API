package umonaz.omnibus.door.domain.model;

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
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.door.domain.model.vo.CurrentSignSetting;

@Entity
@Table(
        name = "current_sign",
        schema = "omnibus",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "current_sign_composite_key",
                        columnNames = {"current_door_decoration", "sign_element_id"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
@Getter
@Access(AccessType.FIELD)
public class CurrentSign extends BasicTime {

    @EmbeddedId
    private CurrentSignId currentSignId;

    @MapsId(value = "doorId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_door_decoration", referencedColumnName = "current_door_decoration", nullable = false)
    private CurrentDoorDecoration currentDoorDecoration;

    @MapsId(value = "doorElementId")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sign_element_id", referencedColumnName = "door_element_id")
    private Sign sign;

    @Embedded
    private CurrentSignSetting currentSignSetting;

    public static CurrentSign of(
            final Sign sign,
            final CurrentDoorDecoration currentDoorDecoration,
            final CurrentSignSetting currentSignSetting) {
        return CurrentSign.builder()
                .currentSignId(CurrentSignId.of(currentDoorDecoration, sign))
                .sign(sign)
                .currentDoorDecoration(currentDoorDecoration)
                .currentSignSetting(currentSignSetting.of(sign))
                .build();
    }
}
