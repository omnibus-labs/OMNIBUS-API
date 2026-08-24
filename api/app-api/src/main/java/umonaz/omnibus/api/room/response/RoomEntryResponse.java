package umonaz.omnibus.api.room.response;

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

    /**
     * 막힌 사유. 클라이언트가 토스트·다이얼로그 문구를 고르는 값이다.
     *
     * <p>FORBIDDEN_NOT_INYEON(인연에게만) / FORBIDDEN_PRIVATE(나만 보기). 들어갈 수 있으면 응답에서 빠진다.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String reasonCode;

    public static RoomEntryResponse of(final RoomEntry roomEntry) {
        return RoomEntryResponse.builder()
                .canEnter(roomEntry.canEnter())
                .reasonCode(roomEntry.reasonCode())
                .build();
    }
}
