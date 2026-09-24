package umonaz.omnibus.door.domain.model.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.stream.Stream;
import umonaz.omnibus.door.exception.NotSupportedEraserSourceException;

/**
 * 지우개 차감의 재원.
 *
 * <p>요청 본문의 {@code source} 를 받는 자리라 문자열 그대로 두지 않는다. 재원마다 잔량이 있는 곳과 차감 경로가 다르므로, 무엇으로 지웠는지를
 * 이름으로 구분한다.
 */
public enum EraserSource {

    /** 계정에 지급된 무료 지우개. 잔량은 {@code door.eraser_count} 하나로 관리한다. */
    FREE,

    /**
     * 보상형 광고를 봐서 얻는 지우개.
     *
     * <p>무료를 다 쓴 뒤의 재원이다. 오픈 베타 동안 인앱 결제 자리를 광고 시청이 대신하므로 「유료」가 아니라 「광고로 받은」이 정확하다.
     *
     * <p><b>{@code door.eraser_count} 를 건드리지 않는다.</b> 그 칸은 계정에 지급된 무료 잔량이고, 광고로 받은 1회는 그 잔량과 별개로 쓰인다.
     * 여기서 차감하면 광고를 볼수록 무료 잔량이 줄어든다. 따로 쌓아 두지도 않는다 — 리워드 자체가 이미 한 번 쓸 권리이고,
     * {@code rewarded_ad_verification} 의 {@code consumed_at} 이 쓴 시점을 적는다. 잔량을 한 벌 더 만들면 같은 사실이 두 곳에 적혀 어긋날
     * 자리가 생긴다.
     */
    REWARDED;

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
