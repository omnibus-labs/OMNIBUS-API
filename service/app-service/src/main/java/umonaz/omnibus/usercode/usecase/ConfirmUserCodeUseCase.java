package umonaz.omnibus.usercode.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.exception.HoldMismatchException;
import umonaz.omnibus.usercode.exception.UserCodeAlreadyAssignedException;
import umonaz.omnibus.usercode.port.in.ConfirmUserCodeService;
import umonaz.omnibus.usercode.port.out.UserCodeSaver;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class ConfirmUserCodeUseCase implements ConfirmUserCodeService {

    private final UserLoader userLoader;
    private final UserCodeSaver userCodeSaver;

    @Override
    @Transactional
    public Users confirm(final UUID userId, final UserCodeHold hold, final String requestedUserCode) {
        final UserCode requested = UserCode.parse(requestedUserCode);

        if (!hold.userId().equals(userId) || !hold.userCode().equals(requested)) {
            throw new HoldMismatchException();
        }

        final Users user = userLoader.loadById(userId);
        if (!user.hasNoUserCode()) {
            throw new UserCodeAlreadyAssignedException();
        }

        user.assignUserCode(requested.value());
        userCodeSaver.flushAssignment();

        return user;
    }
}
