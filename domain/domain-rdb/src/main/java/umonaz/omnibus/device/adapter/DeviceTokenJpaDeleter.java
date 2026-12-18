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

    @Override
    @Transactional
    public void deleteAllByUserId(final UUID userId) {
        deviceTokenRepository.deleteAllByUserId(userId);
    }
}
