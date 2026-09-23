package umonaz.omnibus.device.adapter;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.data.annotation.Deleter;
import umonaz.omnibus.device.port.out.DeviceTokenDeleter;
import umonaz.omnibus.device.repository.DeviceTokenRepository;

@Deleter
@RequiredArgsConstructor
public class DeviceTokenJpaDeleter implements DeviceTokenDeleter {

    private final DeviceTokenRepository deviceTokenRepository;

    /** 로그아웃 경로는 트랜잭션 없이 Redis 만 만지던 흐름이라 여기서 연다. */
    @Override
    @Transactional
    public void deleteAllByUserId(final UUID userId) {
        deviceTokenRepository.deleteAllByUserId(userId);
    }
}
