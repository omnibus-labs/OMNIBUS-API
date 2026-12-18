package umonaz.omnibus.room.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.room.projection.RoomEntry;

@Getter
@RequiredArgsConstructor
@Builder
public final class RoomEntryResponse {

    /** 입장 가능 여부 */
    private final boolean canEnter;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String reasonCode;

    public static RoomEntryResponse of(final RoomEntry roomEntry) {
        return RoomEntryResponse.builder()
                .canEnter(roomEntry.canEnter())
                .reasonCode(roomEntry.reasonCode())
                .build();
    }
}
