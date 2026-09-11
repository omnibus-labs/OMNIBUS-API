package umonaz.omnibus.api.device.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.device.rdb.constant.DevicePlatform;
import umonaz.omnibus.device.rdb.entity.DeviceToken;

/**
 * FCM 토큰 등록 요청 본문.
 *
 * <p>토큰 문자를 좁혀 받는다. FCM 토큰은 영숫자와 {@code _ : -} 로만 이뤄지는데, 열어 두면 로그·관리 화면에 그대로
 * 찍히는 값으로 아무 문자열이나 저장할 수 있다.
 *
 * @param token FCM 이 이 기기에 발급한 등록 토큰
 * @param platform 기기 운영체제
 */
@Schema(description = "FCM 토큰 등록 요청")
public record FcmTokenRequest(
        @Schema(description = "FCM 등록 토큰", example = "dGVzdC10b2tlbg:APA91bH-sample_Token")
                @NotBlank(message = "토큰이 비어 있습니다.")
                @Size(max = DeviceToken.MAX_TOKEN_LENGTH, message = "토큰이 너무 깁니다.")
                @Pattern(regexp = FcmTokenRequest.TOKEN_PATTERN, message = "토큰 형식이 올바르지 않습니다.")
                String token,
        @Schema(
                        description = "기기 운영체제",
                        example = "ANDROID",
                        allowableValues = {"ANDROID", "IOS"})
                @NotNull(message = "플랫폼이 비어 있습니다.") DevicePlatform platform) {

    /** FCM 토큰이 쓰는 문자. 등록과 해제가 같은 규칙을 쓴다. */
    public static final String TOKEN_PATTERN = "^[A-Za-z0-9_:\\-]+$";
}
