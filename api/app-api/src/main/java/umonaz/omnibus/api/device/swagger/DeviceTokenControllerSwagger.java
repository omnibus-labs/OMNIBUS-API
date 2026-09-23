package umonaz.omnibus.api.device.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import umonaz.omnibus.api.device.request.FcmTokenDeleteRequest;
import umonaz.omnibus.api.device.request.FcmTokenRequest;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;

@Tag(name = "devices", description = "FCM 시스템 푸시를 받을 기기 토큰 API")
public interface DeviceTokenControllerSwagger {

    @Operation(
            description = "FCM 이 이 기기에 발급한 등록 토큰을 로그인 사용자 앞으로 올린다."
                    + " 앱 기동 시와 FirebaseMessaging.onTokenRefresh 때마다 부른다 — 같은 토큰을 다시 올리면 등록 시각만 갱신된다."
                    + " 다른 계정에 묶여 있던 토큰이면 지금 로그인한 사용자에게 옮긴다(계정을 바꾼 기기로 이전 계정의 알림이 가지 않게)."
                    + " 한 사용자는 토큰을 최대 5개까지 가지며, 넘으면 가장 오래 갱신되지 않은 토큰부터 지운다."
                    + " 푸시 on/off 는 이 API 가 아니라 알림 설정(settings) 10종이 가른다 — 토큰은 설정과 무관하게 올린다.",
            summary = "FCM 토큰 등록·갱신")
    public ApiEntity<Void> requestRegisterFcmToken(
            @Valid FcmTokenRequest fcmTokenRequest, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "로그인 사용자의 토큰 하나를 지운다. 이 기기에서 로그아웃하기 직전에 부른다."
                    + " 없거나 다른 사용자의 토큰이어도 같은 성공 응답이다 — 재시도해도 결과가 같고,"
                    + " 응답 차이로 남의 토큰이 있는지 알 수 없다."
                    + " 토큰은 접근 로그에 남지 않도록 경로가 아니라 본문으로 받는다."
                    + " 참고: 로그아웃(POST /api/auth/logout)과 탈퇴는 서버가 그 사용자의 토큰을 전부 지운다 —"
                    + " 이 호출이 네트워크 문제로 빠져도 로그아웃한 기기로 알림이 가지 않는다.",
            summary = "FCM 토큰 해제")
    public ApiEntity<Void> requestUnregisterFcmToken(
            @Valid FcmTokenDeleteRequest fcmTokenDeleteRequest, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
