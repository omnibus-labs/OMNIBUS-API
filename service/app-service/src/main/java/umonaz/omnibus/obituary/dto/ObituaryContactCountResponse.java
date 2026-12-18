package umonaz.omnibus.obituary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class ObituaryContactCountResponse {

    @Schema(description = "주소록에 등록된 인원 수", example = "28")
    private final long count;

    public static ObituaryContactCountResponse of(final long count) {
        return new ObituaryContactCountResponse(count);
    }
}
