package umonaz.omnibus.device.port.out;

import java.util.UUID;

public interface DeviceTokenDeleter {

    public void deleteAllByUserId(final UUID userId);
}
