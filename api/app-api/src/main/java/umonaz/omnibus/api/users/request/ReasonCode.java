package umonaz.omnibus.api.users.request;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import umonaz.omnibus.users.exception.UserNotSupportedTypeException;

import java.util.stream.Stream;

@Getter
public enum ReasonCode {

    LOW_USAGE("LOW_USAGE", "앱을 자주 사용하지 않아요."),
    TOO_MANY_NOTIFICATIONS("TOO_MANY_NOTIFICATIONS","광고나 알림이 너무 많아요"),
    PRIVACY_CONCERN("PRIVACY_CONCERN","개인정보 보호가 걱정돼요"),
    OTHER("OTHER","기타");

    //4개 중 1개 (앱에서 미선택 시 버튼 비활성)
    private final String reasonCode;

    private final String reasonDetail;

    ReasonCode( final String reasonCode, final String reasonDetail) {
        this.reasonCode = reasonCode;
        this.reasonDetail = reasonDetail;
    }

    public static ReasonCode fromReasonCode(final String code) {
        return Stream.of(values())
                .filter(reasonCode -> reasonCode.getReasonCode().equalsIgnoreCase(code))
                .findAny()
                .orElseThrow(UserNotSupportedTypeException::new);
    }

    @JsonCreator
    public static ReasonCode creator(final String code) {
        return ReasonCode.fromReasonCode(code);
    }

}
