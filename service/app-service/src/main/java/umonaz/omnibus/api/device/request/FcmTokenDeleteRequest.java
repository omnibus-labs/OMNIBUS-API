package umonaz.omnibus.api.device.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.device.rdb.entity.DeviceToken;

/**
 * FCM 토큰 해제 요청 본문.
 *
 * <p>토큰을 경로나 쿼리가 아니라 본문으로 받는다. URL 은 접근 로그와 프록시 로그에 그대로 남는데, 토큰을 가진 사람은
 * 그 기기로 푸시를 보낼 수 있다.
 *
 * @param token 지울 FCM 등록 토큰
 */
@Schema(description = "FCM 토큰 해제 요청")
public record FcmTokenDeleteRequest(
        @Schema(description = "FCM 등록 토큰", example = "dGVzdC10b2tlbg:APA91bH-sample_Token")
                @NotBlank(message = "토큰이 비어 있습니다.")
                @Size(max = DeviceToken.MAX_TOKEN_LENGTH, message = "토큰이 너무 깁니다.")
                @Pattern(regexp = FcmTokenRequest.TOKEN_PATTERN, message = "토큰 형식이 올바르지 않습니다.")
                String token) {}
