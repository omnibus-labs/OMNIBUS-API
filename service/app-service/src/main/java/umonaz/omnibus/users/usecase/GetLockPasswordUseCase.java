package umonaz.omnibus.users.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.port.in.GetLockPasswordService;
import umonaz.omnibus.users.port.out.LockPasswordLoader;

@UseCase
@RequiredArgsConstructor
public class GetLockPasswordUseCase implements GetLockPasswordService {

    private final LockPasswordLoader lockPasswordLoader;

    @Override
    @Transactional(readOnly = true)
    public boolean isRegistered(final UUID userId) {
        return lockPasswordLoader.existsByUserId(userId);
    }
}
