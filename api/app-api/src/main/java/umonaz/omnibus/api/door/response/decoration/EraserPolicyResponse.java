package umonaz.omnibus.api.door.response.decoration;

import io.swagger.v3.oas.annotations.media.Schema;
import umonaz.omnibus.door.domain.model.Door;

/**
 * 지우개 정책 안내. 꾸미기 UI 가 「무료 N회」를 그리는 데 쓴다.
 *
 * <p>잔량·유료 보유 수·구매 내역은 담지 않는다. 카탈로그는 사용자와 무관한 공용 응답이라 캐시되는데, 사용자별로 달라지는 값이 섞이면
 * 다른 사람의 잔량이 보인다. 잔량의 기준은 GET /api/mydoor 의 {@code eraserCount} 와 차감 API 뿐이다.
 */
public record EraserPolicyResponse(
        @Schema(description = "계정당 무료 지급 횟수", example = "3") int freeAllowance,
        @Schema(description = "무료 지급 재충전 주기", example = "none") String resetPeriod) {

    /**
     * 재충전 없음.
     *
     * <p>지급은 문을 만들 때 한 번뿐이고 되돌려주는 배치가 없다. 주기가 생기면 리셋 스케줄과 기준 시간대를 함께 정해야 하므로, 값을
     * 미리 열어 두는 대신 그때 문자열을 늘린다.
     */
    private static final String RESET_PERIOD_NONE = "none";

    public static EraserPolicyResponse ofFree() {
        return new EraserPolicyResponse(Door.FREE_ERASER_ALLOWANCE, RESET_PERIOD_NONE);
    }
}
