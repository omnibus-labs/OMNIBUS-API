package umonaz.omnibus.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.device.rdb.constant.DevicePlatform;
import umonaz.omnibus.device.rdb.entity.DeviceToken;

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

    public static final String TOKEN_PATTERN = "^[A-Za-z0-9_:\\-]+$";
}
