package umonaz.omnibus.api.users.request;

import com.fasterxml.jackson.annotation.JsonCreator;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.stream.Stream;
import lombok.Getter;
import umonaz.omnibus.users.exception.UserNotSupportedTypeException;

@Getter
@Schema(
        description = "회원 탈퇴 사유 코드 (4개 중 1개, 앱에서 미선택 시 탈퇴 버튼 비활성)\n"
                + "- LOW_USAGE: 앱을 자주 사용하지 않아요.\n"
                + "- TOO_MANY_NOTIFICATIONS: 광고나 알림이 너무 많아요.\n"
                + "- PRIVACY_CONCERN: 개인정보 보호가 걱정돼요.\n"
                + "- OTHER: 기타 (reasonDetail 5자 이상 필수)")
public enum ReasonCode {
    LOW_USAGE("LOW_USAGE", "앱을 자주 사용하지 않아요."),
    TOO_MANY_NOTIFICATIONS("TOO_MANY_NOTIFICATIONS", "광고나 알림이 너무 많아요."),
    PRIVACY_CONCERN("PRIVACY_CONCERN", "개인정보 보호가 걱정돼요."),
    OTHER("OTHER", "기타");

    private final String reasonCode;
    private final String description;

    ReasonCode(final String reasonCode, final String description) {
        this.reasonCode = reasonCode;
        this.description = description;
    }

    @JsonCreator
    public static ReasonCode fromReasonCode(final String code) {
        return Stream.of(values())
                .filter(reasonCode -> reasonCode.getReasonCode().equalsIgnoreCase(code))
                .findAny()
                .orElseThrow(UserNotSupportedTypeException::new);
    }
}
