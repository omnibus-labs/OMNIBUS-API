package umonaz.omnibus.door.domain.model.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.stream.Stream;
import umonaz.omnibus.door.exception.NotSupportedEraserSourceException;

/**
 * 지우개 차감의 재원. 지금은 무료 지급분만 있다.
 *
 * <p>값이 하나뿐이지만 요청 본문의 {@code source} 를 받는 자리라 문자열 그대로 두지 않는다. 유료 지우개는 보유 수량과 구매 내역이 따로 있어 차감 경로가
 * 다르므로, 그때 상수 하나만 늘리면 되도록 지금부터 재원을 이름으로 구분한다.
 */
public enum EraserSource {

    /** 계정에 지급된 무료 지우개. 잔량은 {@code door.eraser_count} 하나로 관리한다. */
    FREE;

    /**
     * 요청 본문의 문자열을 재원으로 해석한다.
     *
     * <p>Jackson 기본 변환은 알 수 없는 값을 {@code HttpMessageNotReadableException} 으로 던져 오류 코드가 사라지므로, 다른 enum
     * (VisitPermission 등)과 같이 도메인 예외로 바꿔 400 과 코드를 함께 돌려준다.
     */
    @JsonCreator
    public static EraserSource of(final String value) {
        return Stream.of(values())
                .filter(source -> source.name().equalsIgnoreCase(value))
                .findAny()
                .orElseThrow(NotSupportedEraserSourceException::new);
    }
}
