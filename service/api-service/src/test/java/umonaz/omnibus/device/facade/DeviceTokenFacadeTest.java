package umonaz.omnibus.device.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import umonaz.omnibus.device.rdb.constant.DevicePlatform;
import umonaz.omnibus.device.rdb.entity.DeviceToken;
import umonaz.omnibus.device.repository.DeviceTokenRepository;

@DisplayName("DeviceTokenFacade — 기기 토큰 등록·해제")
class DeviceTokenFacadeTest {

    private DeviceTokenRepository deviceTokenRepository;
    private DeviceTokenFacade deviceTokenFacade;
    private UUID userId;

    @BeforeEach
    void setUp() {
        deviceTokenRepository = mock(DeviceTokenRepository.class);
        deviceTokenFacade = new DeviceTokenFacade(deviceTokenRepository);
        userId = UUID.randomUUID();
    }

    @Test
    @DisplayName("토큰을 로그인 사용자 앞으로 등록한다")
    void 등록() {
        deviceTokenFacade.register(userId, "token-a", DevicePlatform.IOS);

        verify(deviceTokenRepository)
                .register(any(UUID.class), eq(userId), eq("token-a"), eq("IOS"), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("상한(5개) 안이면 아무것도 지우지 않는다")
    void 상한안() {
        given(deviceTokenRepository.findAllByUserIdOrderByLastRegisteredAtDesc(userId))
                .willReturn(tokens(5));

        deviceTokenFacade.register(userId, "token-a", DevicePlatform.ANDROID);

        verify(deviceTokenRepository, never()).deleteAll(any());
    }

    @Test
    @DisplayName("상한을 넘으면 가장 오래 갱신되지 않은 토큰부터 지운다 — 한 사람이 토큰을 무한히 올려 발송을 부풀리지 못하게")
    void 상한초과_오래된것부터() {
        List<DeviceToken> newestFirst = tokens(7);
        given(deviceTokenRepository.findAllByUserIdOrderByLastRegisteredAtDesc(userId))
                .willReturn(newestFirst);

        deviceTokenFacade.register(userId, "token-a", DevicePlatform.ANDROID);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Iterable<DeviceToken>> captor = ArgumentCaptor.forClass(Iterable.class);
        verify(deviceTokenRepository).deleteAll(captor.capture());
        assertThat(captor.getValue()).containsExactly(newestFirst.get(5), newestFirst.get(6));
    }

    @Test
    @DisplayName("해제는 로그인 사용자의 토큰으로만 좁혀 지운다")
    void 해제() {
        deviceTokenFacade.unregister(userId, "token-a");

        verify(deviceTokenRepository).deleteByUserIdAndToken(userId, "token-a");
        verify(deviceTokenRepository, never()).deleteAllByTokenIn(any());
        verify(deviceTokenRepository, never()).register(any(), any(), anyString(), anyString(), any());
    }

    private static List<DeviceToken> tokens(final int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> DeviceToken.builder()
                        .id(UUID.randomUUID())
                        .token("token-" + i)
                        .build())
                .toList();
    }
}
