package umonaz.omnibus.room.rdb.core.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.room.RoomErrorCode;
import umonaz.omnibus.room.exception.NotSupportedVisitPermissionException;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum VisitPermission {

    /** 모두 개방 */
    OPEN_TO_ALL("모두 개방", null),

    /** 인연에게만 */
    INYEON_ONLY("인연에게만", RoomErrorCode.FORBIDDEN_NOT_INYEON),

    /** 나만 보기 */
    PRIVATE_ONLY("나만 보기", RoomErrorCode.FORBIDDEN_PRIVATE);

    private final String description;

    private final RoomErrorCode deniedErrorCode;

    public boolean allows(final UUID ownerUserId, final UUID viewerUserId, final boolean inyeon) {
        final boolean owner = ownerUserId.equals(viewerUserId);
        return switch (this) {
            case OPEN_TO_ALL -> true;
            case INYEON_ONLY -> owner || inyeon;
            case PRIVATE_ONLY -> owner;
        };
    }

    public String getDeniedReasonCode() {
        return Objects.isNull(this.deniedErrorCode) ? null : this.deniedErrorCode.code();
    }

    @JsonCreator
    public static VisitPermission of(final String value) {
        return Stream.of(values())
                .filter(permission -> permission.name().equalsIgnoreCase(value))
                .findAny()
                .orElseThrow(NotSupportedVisitPermissionException::new);
    }
}
