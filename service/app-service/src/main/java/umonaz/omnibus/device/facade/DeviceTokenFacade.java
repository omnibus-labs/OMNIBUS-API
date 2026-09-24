package umonaz.omnibus.device.facade;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.device.rdb.constant.DevicePlatform;
import umonaz.omnibus.device.rdb.entity.DeviceToken;
import umonaz.omnibus.device.repository.DeviceTokenRepository;
import umonaz.omnibus.utils.KstTime;

/**
 * 앱이 FCM 에서 받은 기기 토큰을 서버에 올리고 내리는 창구.
 *
 * <p>푸시를 <b>보내는</b> 쪽은 여기 없다. 발송은 알림을 만든 흐름이 커밋된 뒤 {@code PushDispatcher} 가 따로 한다.
 * 토큰 등록은 사용자가 기다리는 요청이고 발송은 늦어도 되는 일이라 둘의 실패가 서로 번지지 않게 나눠 둔다.
 */
@Service
@RequiredArgsConstructor
public class DeviceTokenFacade {

    private final DeviceTokenRepository deviceTokenRepository;

    /**
     * 토큰을 등록하거나 갱신한다. 다른 계정에 묶여 있던 토큰이면 지금 로그인한 사람에게 옮긴다.
     *
     * <p>등록 뒤 사용자당 상한({@link DeviceToken#MAX_TOKENS_PER_USER})을 넘은 토큰은 가장 오래 갱신되지 않은 것부터
     * 지운다. 방금 올린 토큰은 가장 최근이라 지워지지 않는다.
     */
    @Transactional
    public void register(final UUID userId, final String token, final DevicePlatform platform) {
        deviceTokenRepository.register(UUID.randomUUID(), userId, token, platform.name(), now());
        trimOverflow(userId);
    }

    /**
     * 내 토큰 하나를 지운다. 없거나 남의 토큰이어도 조용히 성공한다.
     *
     * <p>로그아웃 직전에 부르는 호출이라 네트워크가 끊겨 앱이 다시 보내는 일이 흔하다. 두 번째 호출이 실패하면 앱은
     * 로그아웃을 멈출 이유가 없는데도 오류를 받는다. 응답이 같으니 남의 토큰이 있는지도 드러나지 않는다.
     */
    @Transactional
    public void unregister(final UUID userId, final String token) {
        deviceTokenRepository.deleteByUserIdAndToken(userId, token);
    }

    private void trimOverflow(final UUID userId) {
        final List<DeviceToken> newestFirst = deviceTokenRepository.findAllByUserIdOrderByLastRegisteredAtDesc(userId);
        if (newestFirst.size() > DeviceToken.MAX_TOKENS_PER_USER) {
            deviceTokenRepository.deleteAll(newestFirst.subList(DeviceToken.MAX_TOKENS_PER_USER, newestFirst.size()));
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(KstTime.ZONE);
    }
}
