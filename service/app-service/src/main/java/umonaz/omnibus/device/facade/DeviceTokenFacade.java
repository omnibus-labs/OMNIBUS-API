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

@Service
@RequiredArgsConstructor
public class DeviceTokenFacade {

    private final DeviceTokenRepository deviceTokenRepository;

    @Transactional
    public void register(final UUID userId, final String token, final DevicePlatform platform) {
        deviceTokenRepository.register(UUID.randomUUID(), userId, token, platform.name(), now());
        trimOverflow(userId);
    }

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
