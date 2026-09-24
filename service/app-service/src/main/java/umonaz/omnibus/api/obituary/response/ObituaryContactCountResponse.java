package umonaz.omnibus.api.obituary.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 주소록 인원 수 응답.
 *
 * <p>숫자 하나만 내려주지만 객체로 감싼다. 방 장식·요약 카드처럼 개수를 쓰는 화면이 늘면 「몇 명까지 등록할 수 있는지」 같은 값이 옆에 붙는데,
 * 그때 응답 타입이 바뀌면 이미 배포된 앱이 깨진다.
 */
@Getter
@RequiredArgsConstructor
public final class ObituaryContactCountResponse {

    @Schema(description = "주소록에 등록된 인원 수", example = "28")
    private final long count;

    public static ObituaryContactCountResponse of(final long count) {
        return new ObituaryContactCountResponse(count);
    }
}
