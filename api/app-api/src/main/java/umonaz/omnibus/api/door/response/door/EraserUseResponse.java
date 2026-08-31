package umonaz.omnibus.api.door.response.door;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 지우개 1회 차감 결과.
 *
 * <p>내려주는 값은 차감 뒤 잔량 하나다. GET /api/mydoor 의 {@code eraserCount} 와 같은 값이라, 앱은 이 응답만으로 화면을
 * 갱신하고 문 전체를 다시 조회하지 않아도 된다.
 */
public record EraserUseResponse(@Schema(description = "차감 후 남은 무료 지우개 횟수", example = "2") Integer eraserCount) {

    public static EraserUseResponse of(final Integer eraserCount) {
        return new EraserUseResponse(eraserCount);
    }
}
